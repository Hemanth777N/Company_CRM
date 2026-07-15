-- PostgreSQL DDL Scripts for Team CRM System
-- Target: Supabase PostgreSQL
-- Generated: June 12, 2026

-- =====================================================
-- TABLE: users
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    enabled BOOLEAN NOT NULL DEFAULT true,
    phone_number VARCHAR(20),
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW())::BIGINT * 1000,
    updated_at BIGINT,
    CONSTRAINT chk_role CHECK (role IN ('ADMIN', 'MANAGER', 'USER'))
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);


-- =====================================================
-- TABLE: companies
-- =====================================================
CREATE TABLE IF NOT EXISTS companies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    registration_number VARCHAR(100) UNIQUE,
    email VARCHAR(255),
    phone VARCHAR(20),
    website VARCHAR(255),
    description VARCHAR(500),
    industry VARCHAR(100),
    address VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    zip_code VARCHAR(20),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW())::BIGINT * 1000,
    updated_at BIGINT
);

CREATE INDEX idx_companies_name ON companies(name);
CREATE INDEX idx_companies_registration ON companies(registration_number);
CREATE INDEX idx_companies_active ON companies(active);


-- =====================================================
-- TABLE: hr_contacts
-- =====================================================
CREATE TABLE IF NOT EXISTS hr_contacts (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    designation VARCHAR(100),
    department VARCHAR(100),
    company_id BIGINT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW())::BIGINT * 1000,
    updated_at BIGINT,
    CONSTRAINT fk_hr_contacts_company FOREIGN KEY (company_id)
        REFERENCES companies(id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE INDEX idx_hr_contacts_company_id ON hr_contacts(company_id);
CREATE INDEX idx_hr_contacts_email ON hr_contacts(email);
CREATE INDEX idx_hr_contacts_department ON hr_contacts(department);
CREATE INDEX idx_hr_contacts_active ON hr_contacts(active);


-- =====================================================
-- TABLE: hr_updates
-- =====================================================
CREATE TABLE IF NOT EXISTS hr_updates (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    update_type VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    hr_contact_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW())::BIGINT * 1000,
    updated_at BIGINT,
    CONSTRAINT fk_hr_updates_hr_contact FOREIGN KEY (hr_contact_id)
        REFERENCES hr_contacts(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_hr_updates_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_update_type CHECK (update_type IN ('PROMOTION', 'TERMINATION', 'TRANSFER', 'LEAVE', 'SALARY_REVISION', 'PERFORMANCE_REVIEW', 'TRAINING', 'GENERAL')),
    CONSTRAINT chk_update_status CHECK (status IN ('OPEN', 'IN_PROGRESS', 'COMPLETED', 'PENDING_APPROVAL', 'REJECTED', 'ARCHIVED'))
);

CREATE INDEX idx_hr_updates_hr_contact_id ON hr_updates(hr_contact_id);
CREATE INDEX idx_hr_updates_user_id ON hr_updates(user_id);
CREATE INDEX idx_hr_updates_status ON hr_updates(status);
CREATE INDEX idx_hr_updates_update_type ON hr_updates(update_type);
CREATE INDEX idx_hr_updates_created_at ON hr_updates(created_at);


-- =====================================================
-- TABLE: reminders
-- =====================================================
CREATE TABLE IF NOT EXISTS reminders (
    id BIGSERIAL PRIMARY KEY,
    description VARCHAR(500) NOT NULL,
    reminder_date BIGINT NOT NULL,
    reminder_time VARCHAR(5),
    priority VARCHAR(50) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    hr_contact_id BIGINT NOT NULL,
    completed_at BIGINT,
    created_at BIGINT NOT NULL DEFAULT EXTRACT(EPOCH FROM NOW())::BIGINT * 1000,
    updated_at BIGINT,
    CONSTRAINT fk_reminders_hr_contact FOREIGN KEY (hr_contact_id)
        REFERENCES hr_contacts(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_priority CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'URGENT')),
    CONSTRAINT chk_reminder_status CHECK (status IN ('PENDING', 'SENT', 'COMPLETED', 'SNOOZED', 'CANCELLED')),
    CONSTRAINT chk_reminder_time_format CHECK (reminder_time IS NULL OR reminder_time ~ '^([0-1][0-9]|2[0-3]):[0-5][0-9]$')
);

CREATE INDEX idx_reminders_hr_contact_id ON reminders(hr_contact_id);
CREATE INDEX idx_reminders_reminder_date ON reminders(reminder_date);
CREATE INDEX idx_reminders_status ON reminders(status);
CREATE INDEX idx_reminders_priority ON reminders(priority);
CREATE INDEX idx_reminders_created_at ON reminders(created_at);


-- =====================================================
-- VIEWS (Optional - for common queries)
-- =====================================================

-- View: Active HR Contacts with Company Info
CREATE OR REPLACE VIEW v_active_hr_contacts AS
SELECT
    h.id,
    h.first_name,
    h.last_name,
    h.email,
    h.phone_number,
    h.designation,
    h.department,
    c.id AS company_id,
    c.name AS company_name,
    h.created_at,
    h.updated_at
FROM hr_contacts h
JOIN companies c ON h.company_id = c.id
WHERE h.active = true AND c.active = true;


-- View: Pending HR Updates with Full Details
CREATE OR REPLACE VIEW v_pending_updates AS
SELECT
    hu.id,
    hu.title,
    hu.description,
    hu.update_type,
    hu.status,
    h.id AS hr_contact_id,
    h.first_name AS hr_first_name,
    h.last_name AS hr_last_name,
    h.email AS hr_email,
    c.id AS company_id,
    c.name AS company_name,
    u.id AS created_by_user_id,
    u.first_name AS created_by_first_name,
    u.last_name AS created_by_last_name,
    hu.created_at,
    hu.updated_at
FROM hr_updates hu
JOIN hr_contacts h ON hu.hr_contact_id = h.id
JOIN companies c ON h.company_id = c.id
JOIN users u ON hu.user_id = u.id
WHERE hu.status IN ('OPEN', 'IN_PROGRESS', 'PENDING_APPROVAL');


-- View: Outstanding Reminders
CREATE OR REPLACE VIEW v_outstanding_reminders AS
SELECT
    r.id,
    r.description,
    r.reminder_date,
    r.reminder_time,
    r.priority,
    r.status,
    h.id AS hr_contact_id,
    h.first_name AS hr_first_name,
    h.last_name AS hr_last_name,
    h.email AS hr_email,
    c.id AS company_id,
    c.name AS company_name,
    r.created_at,
    r.updated_at
FROM reminders r
JOIN hr_contacts h ON r.hr_contact_id = h.id
JOIN companies c ON h.company_id = c.id
WHERE r.status IN ('PENDING', 'SNOOZED')
ORDER BY r.reminder_date ASC, r.priority DESC;

