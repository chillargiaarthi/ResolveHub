-- ==============================================================================
-- ResolveHub Flyway Migration V4: Fix Complaint Timestamps & Analytics Views
-- ==============================================================================

-- 1. Correct Demo Complaints Timestamps
-- Derives the true historical created_at from sla_due_at and SLA duration rules:
-- created_at = sla_due_at - (default_sla_hours * priority_multiplier)
UPDATE complaints c
SET 
    created_at = (c.sla_due_at - ((cat.default_sla_hours * CASE c.priority 
        WHEN 'URGENT' THEN 0.25 
        WHEN 'HIGH' THEN 0.5 
        WHEN 'MEDIUM' THEN 1.0 
        WHEN 'LOW' THEN 2.0 
        ELSE 1.0 
    END) || ' hours')::INTERVAL),
    updated_at = COALESCE(c.closed_at, c.resolved_at, (c.sla_due_at - ((cat.default_sla_hours * CASE c.priority 
        WHEN 'URGENT' THEN 0.25 
        WHEN 'HIGH' THEN 0.5 
        WHEN 'MEDIUM' THEN 1.0 
        WHEN 'LOW' THEN 2.0 
        ELSE 1.0 
    END) || ' hours')::INTERVAL))
FROM categories cat
WHERE c.category_id = cat.id
  AND (c.resolved_at < c.created_at OR c.ticket_number LIKE 'SBX-2026-%');

-- 2. Synchronize Complaint Activities Timelines
UPDATE complaint_activities ca
SET created_at = c.created_at
FROM complaints c
WHERE ca.complaint_id = c.id 
  AND ca.activity_type = 'TICKET_CREATED' 
  AND ca.created_at > c.created_at;

UPDATE complaint_activities ca
SET created_at = LEAST(c.created_at + INTERVAL '1 hour', COALESCE(c.resolved_at, CURRENT_TIMESTAMP))
FROM complaints c
WHERE ca.complaint_id = c.id 
  AND ca.activity_type IN ('STAFF_ASSIGNED', 'STAFF_REASSIGNED') 
  AND ca.created_at > c.created_at;

UPDATE complaint_activities ca
SET created_at = LEAST(c.created_at + INTERVAL '2 hours', COALESCE(c.resolved_at, CURRENT_TIMESTAMP))
FROM complaints c
WHERE ca.complaint_id = c.id 
  AND ca.activity_type = 'STATUS_CHANGED' 
  AND ca.created_at > c.created_at;

UPDATE complaint_activities ca
SET created_at = c.resolved_at
FROM complaints c
WHERE ca.complaint_id = c.id 
  AND ca.activity_type = 'RESOLVED' 
  AND c.resolved_at IS NOT NULL;

UPDATE complaint_activities ca
SET created_at = COALESCE(c.closed_at, c.resolved_at + INTERVAL '12 hours')
FROM complaints c
WHERE ca.complaint_id = c.id 
  AND ca.activity_type IN ('CLOSED', 'FEEDBACK_SUBMITTED') 
  AND c.resolved_at IS NOT NULL;

-- 3. Synchronize Feedback Timestamps
UPDATE feedback f
SET created_at = COALESCE(c.closed_at, c.resolved_at + INTERVAL '12 hours')
FROM complaints c
WHERE f.complaint_id = c.id 
  AND c.resolved_at IS NOT NULL;

-- 4. Recreate View 1: vw_complaints_master (Guarded Duration)
CREATE OR REPLACE VIEW vw_complaints_master AS
SELECT 
    c.id AS complaint_id,
    c.ticket_number,
    c.title,
    c.priority,
    c.status,
    cat.name AS category_name,
    c.customer_id, -- Non-PII identifier
    c.assigned_staff_id,
    u_staff.full_name AS staff_name,
    c.created_at,
    c.sla_due_at,
    c.resolved_at,
    c.closed_at,
    CASE
        WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at <= c.sla_due_at THEN 'MET_SLA'
        WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at > c.sla_due_at THEN 'RESOLVED_LATE'
        WHEN c.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND CURRENT_TIMESTAMP <= c.sla_due_at THEN 'PENDING_ON_TRACK'
        WHEN c.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND CURRENT_TIMESTAMP > c.sla_due_at THEN 'PENDING_OVERDUE'
        ELSE 'OTHER'
    END AS sla_performance_status,
    CASE 
        WHEN c.resolved_at IS NOT NULL AND c.resolved_at >= c.created_at 
        THEN ROUND((EXTRACT(EPOCH FROM (c.resolved_at - c.created_at)) / 3600.0)::numeric, 2)
        ELSE NULL
    END AS resolution_duration_hours,
    f.rating AS customer_rating,
    f.comments AS customer_feedback
FROM complaints c
JOIN categories cat ON c.category_id = cat.id
LEFT JOIN users u_staff ON c.assigned_staff_id = u_staff.id
LEFT JOIN feedback f ON c.id = f.complaint_id;

-- 5. Recreate View 2: vw_staff_performance (Subquery Isolation to Prevent Join Duplication)
CREATE OR REPLACE VIEW vw_staff_performance AS
SELECT 
    u.id AS staff_id,
    u.full_name AS staff_name,
    COUNT(c.id) AS total_assigned,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') THEN 1 END) AS total_resolved,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at <= c.sla_due_at THEN 1 END) AS on_time_resolutions,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at > c.sla_due_at THEN 1 END) AS late_resolutions,
    COUNT(CASE WHEN c.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND CURRENT_TIMESTAMP > c.sla_due_at THEN 1 END) AS current_overdue_tickets,
    ROUND(AVG(CASE WHEN c.resolved_at IS NOT NULL AND c.resolved_at >= c.created_at THEN EXTRACT(EPOCH FROM (c.resolved_at - c.created_at)) / 3600.0 END)::numeric, 2) AS avg_resolution_hours,
    ROUND(
        (COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at <= c.sla_due_at THEN 1 END)::DECIMAL / 
        NULLIF(COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') THEN 1 END), 0)) * 100, 2
    ) AS sla_compliance_rate_percent,
    fb.avg_customer_rating
FROM users u
LEFT JOIN complaints c ON u.id = c.assigned_staff_id
LEFT JOIN (
    SELECT 
        c2.assigned_staff_id,
        ROUND(AVG(f2.rating)::numeric, 2) AS avg_customer_rating
    FROM complaints c2
    JOIN feedback f2 ON c2.id = f2.complaint_id
    GROUP BY c2.assigned_staff_id
) fb ON u.id = fb.assigned_staff_id
WHERE u.role = 'ROLE_SUPPORT_STAFF'
GROUP BY u.id, u.full_name, fb.avg_customer_rating;

-- 6. Recreate View 3: vw_category_monthly_trends
CREATE OR REPLACE VIEW vw_category_monthly_trends AS
SELECT 
    TO_CHAR(c.created_at, 'YYYY-MM') AS month_year,
    cat.name AS category_name,
    c.priority,
    COUNT(c.id) AS total_complaints,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') THEN 1 END) AS resolved_count,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at > c.sla_due_at THEN 1 END) AS resolved_late_count,
    COUNT(CASE WHEN c.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND CURRENT_TIMESTAMP > c.sla_due_at THEN 1 END) AS pending_overdue_count
FROM complaints c
JOIN categories cat ON c.category_id = cat.id
GROUP BY TO_CHAR(c.created_at, 'YYYY-MM'), cat.name, c.priority
ORDER BY month_year DESC, total_complaints DESC;

-- 7. Recreate View 4: vw_sla_metrics (Guarded Duration)
CREATE OR REPLACE VIEW vw_sla_metrics AS
SELECT
    COUNT(*) AS total_complaints,
    COUNT(CASE WHEN status IN ('SUBMITTED', 'ASSIGNED', 'IN_PROGRESS') THEN 1 END) AS active_complaints,
    COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') THEN 1 END) AS resolved_complaints,
    COUNT(CASE WHEN status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND CURRENT_TIMESTAMP > sla_due_at THEN 1 END) AS pending_overdue_complaints,
    COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') AND resolved_at > sla_due_at THEN 1 END) AS resolved_late_complaints,
    COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') AND resolved_at <= sla_due_at THEN 1 END) AS met_sla_complaints,
    ROUND((AVG(CASE WHEN resolved_at IS NOT NULL AND resolved_at >= created_at THEN EXTRACT(EPOCH FROM (resolved_at - created_at)) / 3600.0 END))::numeric, 2) AS overall_avg_resolution_hours,
    ROUND(
        (COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') AND resolved_at <= sla_due_at THEN 1 END)::DECIMAL / 
        NULLIF(COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') THEN 1 END), 0)) * 100, 2
    ) AS overall_sla_compliance_percent
FROM complaints;

-- 8. Re-grant permissions to powerbi_reader if role exists
DO $$
BEGIN
    IF EXISTS (SELECT FROM pg_roles WHERE rolname = 'powerbi_reader') THEN
        GRANT SELECT ON vw_complaints_master TO powerbi_reader;
        GRANT SELECT ON vw_staff_performance TO powerbi_reader;
        GRANT SELECT ON vw_category_monthly_trends TO powerbi_reader;
        GRANT SELECT ON vw_sla_metrics TO powerbi_reader;
    END IF;
END
$$;
