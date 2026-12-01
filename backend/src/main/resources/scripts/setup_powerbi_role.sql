-- ==============================================================================
-- ResolveHub: Dedicated Read-Only Database Role for Power BI Integration
-- ==============================================================================
-- INSTRUCTIONS FOR DATABASE ADMINISTRATOR / NEON CONSOLE:
-- 1. In your Neon SQL Editor or psql terminal connected as the database admin/owner:
-- 2. Replace 'YOUR_SECURE_PASSWORD_HERE' below with a strong, generated password.
-- 3. Run this script to provision the read-only user.
-- 4. In Power BI Desktop:
--    - Choose "Get Data" -> "PostgreSQL database"
--    - Server: your-neon-endpoint.neon.tech
--    - Database: neondb
--    - Data Connectivity mode: DirectQuery or Import
--    - User: powerbi_reader
--    - Password: <the secure password configured below>
-- ==============================================================================

DO $$
BEGIN
    -- Check if role already exists, create if not
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'powerbi_reader') THEN
        CREATE ROLE powerbi_reader WITH LOGIN PASSWORD 'YOUR_SECURE_PASSWORD_HERE' NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT;
    ELSE
        ALTER ROLE powerbi_reader WITH PASSWORD 'YOUR_SECURE_PASSWORD_HERE';
    END IF;
END
$$;

-- Grant Connection and Usage on current database and public schema
GRANT CONNECT ON DATABASE current_database() TO powerbi_reader;
GRANT USAGE ON SCHEMA public TO powerbi_reader;

-- Grant SELECT ONLY on the dedicated analytical reporting views
GRANT SELECT ON vw_complaints_master TO powerbi_reader;
GRANT SELECT ON vw_staff_performance TO powerbi_reader;
GRANT SELECT ON vw_category_monthly_trends TO powerbi_reader;
GRANT SELECT ON vw_sla_metrics TO powerbi_reader;

-- Restrict raw table access to protect PII and operational integrity
REVOKE ALL ON users FROM powerbi_reader;
REVOKE ALL ON complaint_activities FROM powerbi_reader;
REVOKE ALL ON notifications FROM powerbi_reader;

-- Ensure read-only access does not extend to new tables automatically
ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON TABLES FROM powerbi_reader;
