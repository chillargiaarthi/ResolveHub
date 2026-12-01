-- ==============================================================================
-- ResolveHub Flyway Migration V3: Analytics Views for Power BI & Executive Dashboards
-- (Note: Customer PII such as email and phone are strictly excluded for data privacy)
-- ==============================================================================

-- 1. Master Complaint View for Power BI Ingestion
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
        WHEN c.resolved_at IS NOT NULL THEN ROUND((EXTRACT(EPOCH FROM (c.resolved_at - c.created_at)) / 3600.0)::numeric, 2)
        ELSE NULL
    END AS resolution_duration_hours,
    f.rating AS customer_rating,
    f.comments AS customer_feedback
FROM complaints c
JOIN categories cat ON c.category_id = cat.id
LEFT JOIN users u_staff ON c.assigned_staff_id = u_staff.id
LEFT JOIN feedback f ON c.id = f.complaint_id;

-- 2. Staff Performance View
CREATE OR REPLACE VIEW vw_staff_performance AS
SELECT 
    u.id AS staff_id,
    u.full_name AS staff_name,
    COUNT(c.id) AS total_assigned,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') THEN 1 END) AS total_resolved,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at <= c.sla_due_at THEN 1 END) AS on_time_resolutions,
    COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at > c.sla_due_at THEN 1 END) AS late_resolutions,
    COUNT(CASE WHEN c.status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND CURRENT_TIMESTAMP > c.sla_due_at THEN 1 END) AS current_overdue_tickets,
    ROUND(AVG(CASE WHEN c.resolved_at IS NOT NULL THEN EXTRACT(EPOCH FROM (c.resolved_at - c.created_at)) / 3600.0 END)::numeric, 2) AS avg_resolution_hours,
    ROUND(
        (COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') AND c.resolved_at <= c.sla_due_at THEN 1 END)::DECIMAL / 
        NULLIF(COUNT(CASE WHEN c.status IN ('RESOLVED', 'CLOSED') THEN 1 END), 0)) * 100, 2
    ) AS sla_compliance_rate_percent,
    ROUND(AVG(f.rating)::numeric, 2) AS avg_customer_rating
FROM users u
LEFT JOIN complaints c ON u.id = c.assigned_staff_id
LEFT JOIN feedback f ON c.id = f.complaint_id
WHERE u.role = 'ROLE_SUPPORT_STAFF'
GROUP BY u.id, u.full_name;

-- 3. Category Monthly Trends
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

-- 4. High-Level SLA Summary Metrics View
CREATE OR REPLACE VIEW vw_sla_metrics AS
SELECT
    COUNT(*) AS total_complaints,
    COUNT(CASE WHEN status IN ('SUBMITTED', 'ASSIGNED', 'IN_PROGRESS') THEN 1 END) AS active_complaints,
    COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') THEN 1 END) AS resolved_complaints,
    COUNT(CASE WHEN status NOT IN ('RESOLVED', 'CLOSED', 'REJECTED') AND CURRENT_TIMESTAMP > sla_due_at THEN 1 END) AS pending_overdue_complaints,
    COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') AND resolved_at > sla_due_at THEN 1 END) AS resolved_late_complaints,
    COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') AND resolved_at <= sla_due_at THEN 1 END) AS met_sla_complaints,
    ROUND((AVG(CASE WHEN resolved_at IS NOT NULL THEN EXTRACT(EPOCH FROM (resolved_at - created_at)) / 3600.0 END))::numeric, 2) AS overall_avg_resolution_hours,
    ROUND(
        (COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') AND resolved_at <= sla_due_at THEN 1 END)::DECIMAL / 
        NULLIF(COUNT(CASE WHEN status IN ('RESOLVED', 'CLOSED') THEN 1 END), 0)) * 100, 2
    ) AS overall_sla_compliance_percent
FROM complaints;
