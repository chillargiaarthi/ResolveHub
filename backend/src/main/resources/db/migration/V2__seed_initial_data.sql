-- ==============================================================================
-- ResolveHub Flyway Migration V2: Seed Initial Service Categories
-- (Admin credentials are bootstrapped securely at runtime via BCrypt, never hardcoded in SQL)
-- ==============================================================================

INSERT INTO categories (name, description, default_sla_hours, is_active) VALUES
('Technical Issue / Bug', 'Software defects, UI bugs, performance lags, or application crashes', 24, true),
('Billing & Invoicing', 'Discrepancies in billing, refund requests, charge failures, and invoice updates', 24, true),
('Account & Access Security', 'Password resets, 2FA issues, permission escalations, and profile recovery', 12, true),
('Service Outage / Critical Incident', 'Total platform downtime, API unavailability, or critical service interruptions', 4, true),
('Hardware & Equipment', 'Damaged physical hardware, replacement parts, or router/modem issues', 72, true),
('General Inquiry & Feedback', 'Feature suggestions, pre-sales questions, and general product inquiries', 48, true)
ON CONFLICT (name) DO NOTHING;
