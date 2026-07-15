-- PostgreSQL Data Insertion Scripts and Utilities
-- Target: Supabase PostgreSQL
-- Generated: June 12, 2026

-- =====================================================
-- SAMPLE DATA INSERTION (Optional)
-- =====================================================

-- Insert sample users
INSERT INTO users (email, password, first_name, last_name, role, enabled, phone_number) VALUES
('admin@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36gBS/O2', 'Admin', 'User', 'ADMIN', true, '1234567890'),
('manager@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36gBS/O2', 'Manager', 'User', 'MANAGER', true, '1234567891'),
('user@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36gBS/O2', 'Regular', 'User', 'USER', true, '1234567892')
ON CONFLICT (email) DO NOTHING;

-- Insert sample companies
INSERT INTO companies (name, registration_number, email, phone, industry, country, active) VALUES
('Tech Corp', 'REG001', 'info@techcorp.com', '1111111111', 'Technology', 'USA', true),
('Finance Inc', 'REG002', 'info@financeinc.com', '2222222222', 'Finance', 'USA', true),
('Healthcare Plus', 'REG003', 'info@healthcareplus.com', '3333333333', 'Healthcare', 'USA', true)
ON CONFLICT (registration_number) DO NOTHING;


-- =====================================================
-- UTILITY FUNCTIONS
-- =====================================================

-- Function: Get pending reminders for a specific company
CREATE OR REPLACE FUNCTION get_pending_reminders_by_company(p_company_id BIGINT)
RETURNS TABLE (
    id BIGINT,
    description VARCHAR,
    reminder_date BIGINT,
    reminder_time VARCHAR,
    priority VARCHAR,
    hr_contact_name VARCHAR,
    hr_email VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        r.id,
        r.description,
        r.reminder_date,
        r.reminder_time,
        r.priority,
        CONCAT(h.first_name, ' ', h.last_name),
        h.email
    FROM reminders r
    JOIN hr_contacts h ON r.hr_contact_id = h.id
    WHERE h.company_id = p_company_id
        AND r.status = 'PENDING'
    ORDER BY r.reminder_date ASC;
END;
$$ LANGUAGE plpgsql;


-- Function: Get HR contact statistics by company
CREATE OR REPLACE FUNCTION get_hr_contact_stats(p_company_id BIGINT)
RETURNS TABLE (
    total_contacts BIGINT,
    active_contacts BIGINT,
    inactive_contacts BIGINT,
    pending_updates BIGINT,
    pending_reminders BIGINT
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        COUNT(DISTINCT h.id)::BIGINT AS total_contacts,
        COUNT(DISTINCT CASE WHEN h.active = true THEN h.id END)::BIGINT AS active_contacts,
        COUNT(DISTINCT CASE WHEN h.active = false THEN h.id END)::BIGINT AS inactive_contacts,
        COUNT(DISTINCT CASE WHEN hu.status IN ('OPEN', 'IN_PROGRESS', 'PENDING_APPROVAL') THEN hu.id END)::BIGINT AS pending_updates,
        COUNT(DISTINCT CASE WHEN r.status = 'PENDING' THEN r.id END)::BIGINT AS pending_reminders
    FROM hr_contacts h
    LEFT JOIN hr_updates hu ON h.id = hu.hr_contact_id
    LEFT JOIN reminders r ON h.id = r.hr_contact_id
    WHERE h.company_id = p_company_id;
END;
$$ LANGUAGE plpgsql;


-- Function: Archive completed reminders (older than 30 days)
CREATE OR REPLACE FUNCTION archive_old_completed_reminders(p_days_threshold INT DEFAULT 30)
RETURNS INT AS $$
DECLARE
    deleted_count INT;
BEGIN
    DELETE FROM reminders
    WHERE status = 'COMPLETED'
        AND completed_at IS NOT NULL
        AND completed_at < (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - (p_days_threshold * 86400000));

    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;


-- Function: Get overdue reminders
CREATE OR REPLACE FUNCTION get_overdue_reminders()
RETURNS TABLE (
    id BIGINT,
    description VARCHAR,
    reminder_date BIGINT,
    hr_contact_name VARCHAR,
    company_name VARCHAR,
    priority VARCHAR,
    days_overdue INT
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        r.id,
        r.description,
        r.reminder_date,
        CONCAT(h.first_name, ' ', h.last_name),
        c.name,
        r.priority,
        FLOOR((EXTRACT(EPOCH FROM NOW())::BIGINT * 1000 - r.reminder_date) / (86400000))::INT
    FROM reminders r
    JOIN hr_contacts h ON r.hr_contact_id = h.id
    JOIN companies c ON h.company_id = c.id
    WHERE r.status = 'PENDING'
        AND r.reminder_date < (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000)
    ORDER BY r.reminder_date ASC;
END;
$$ LANGUAGE plpgsql;


-- Function: Get high priority pending reminders across all companies
CREATE OR REPLACE FUNCTION get_urgent_reminders()
RETURNS TABLE (
    id BIGINT,
    description VARCHAR,
    reminder_date BIGINT,
    hr_contact_name VARCHAR,
    hr_email VARCHAR,
    company_name VARCHAR,
    priority VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    SELECT
        r.id,
        r.description,
        r.reminder_date,
        CONCAT(h.first_name, ' ', h.last_name),
        h.email,
        c.name,
        r.priority
    FROM reminders r
    JOIN hr_contacts h ON r.hr_contact_id = h.id
    JOIN companies c ON h.company_id = c.id
    WHERE r.status = 'PENDING'
        AND r.priority IN ('HIGH', 'URGENT')
    ORDER BY
        CASE
            WHEN r.priority = 'URGENT' THEN 0
            ELSE 1
        END,
        r.reminder_date ASC;
END;
$$ LANGUAGE plpgsql;


-- Function: Update HR contact last activity timestamp
CREATE OR REPLACE FUNCTION update_hr_contact_activity(p_hr_contact_id BIGINT)
RETURNS BOOLEAN AS $$
BEGIN
    UPDATE hr_contacts
    SET updated_at = EXTRACT(EPOCH FROM NOW())::BIGINT * 1000
    WHERE id = p_hr_contact_id;

    RETURN FOUND;
END;
$$ LANGUAGE plpgsql;


-- =====================================================
-- TRIGGERS
-- =====================================================

-- Trigger: Auto-update reminder status to SENT when it reaches reminder_date
CREATE OR REPLACE FUNCTION trigger_set_reminder_sent()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status = 'PENDING' AND NEW.reminder_date <= (EXTRACT(EPOCH FROM NOW())::BIGINT * 1000) THEN
        NEW.status := 'SENT';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reminder_auto_sent
BEFORE INSERT OR UPDATE ON reminders
FOR EACH ROW
EXECUTE FUNCTION trigger_set_reminder_sent();


-- Trigger: Auto-update timestamp on companies table
CREATE OR REPLACE FUNCTION trigger_update_company_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := EXTRACT(EPOCH FROM NOW())::BIGINT * 1000;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_company_update_timestamp
BEFORE UPDATE ON companies
FOR EACH ROW
EXECUTE FUNCTION trigger_update_company_timestamp();


-- Trigger: Auto-update timestamp on users table
CREATE OR REPLACE FUNCTION trigger_update_user_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := EXTRACT(EPOCH FROM NOW())::BIGINT * 1000;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_user_update_timestamp
BEFORE UPDATE ON users
FOR EACH ROW
EXECUTE FUNCTION trigger_update_user_timestamp();


-- Trigger: Auto-update timestamp on hr_contacts table
CREATE OR REPLACE FUNCTION trigger_update_hr_contact_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := EXTRACT(EPOCH FROM NOW())::BIGINT * 1000;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_hr_contact_update_timestamp
BEFORE UPDATE ON hr_contacts
FOR EACH ROW
EXECUTE FUNCTION trigger_update_hr_contact_timestamp();


-- Trigger: Auto-update timestamp on hr_updates table
CREATE OR REPLACE FUNCTION trigger_update_hr_update_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := EXTRACT(EPOCH FROM NOW())::BIGINT * 1000;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_hr_update_update_timestamp
BEFORE UPDATE ON hr_updates
FOR EACH ROW
EXECUTE FUNCTION trigger_update_hr_update_timestamp();


-- Trigger: Auto-update timestamp on reminders table
CREATE OR REPLACE FUNCTION trigger_update_reminder_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := EXTRACT(EPOCH FROM NOW())::BIGINT * 1000;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_reminder_update_timestamp
BEFORE UPDATE ON reminders
FOR EACH ROW
EXECUTE FUNCTION trigger_update_reminder_timestamp();


-- =====================================================
-- PERMISSIONS (Optional - for security)
-- =====================================================

-- Grant permissions to application user (replace 'app_user' with your Supabase user)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO app_user;
-- GRANT USAGE ON ALL SEQUENCES IN SCHEMA public TO app_user;
-- GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO app_user;

