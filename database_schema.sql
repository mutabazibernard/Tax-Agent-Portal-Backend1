-- Tax Agent Portal Database Schema
-- PostgreSQL Database Schema

-- Drop existing tables if needed (use with caution)
-- DROP TABLE IF EXISTS agent_specializations CASCADE;
-- DROP TABLE IF EXISTS agent_privileges CASCADE;
-- DROP TABLE IF EXISTS agent_performance_metrics CASCADE;
-- DROP TABLE IF EXISTS tax_transactions CASCADE;
-- DROP TABLE IF EXISTS compliance_checks CASCADE;
-- DROP TABLE IF EXISTS notifications CASCADE;
-- DROP TABLE IF EXISTS activity_logs CASCADE;
-- DROP TABLE IF EXISTS agent_clients CASCADE;
-- DROP TABLE IF EXISTS license_applications CASCADE;
-- DROP TABLE IF EXISTS users CASCADE;

-- Users table (Admin, Agent, Taxpayer)
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    tin VARCHAR(50) UNIQUE,
    national_id VARCHAR(50) UNIQUE,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'AGENT', 'TAXPAYER')),
    active BOOLEAN NOT NULL DEFAULT true,
    mfa_enabled BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Agent-specific fields
    license_id VARCHAR(50) UNIQUE,
    license_expiry DATE,
    region VARCHAR(100),
    violations INTEGER DEFAULT 0,
    license_status VARCHAR(20) CHECK (license_status IN ('PENDING', 'ACTIVE', 'SUSPENDED', 'REVOKED')),
    company_name VARCHAR(255),
    business_registration VARCHAR(100),
    address TEXT,
    verified BOOLEAN DEFAULT false,
    rating DECIMAL(3,2) DEFAULT 0.0,
    last_login TIMESTAMP
);

-- Agent specializations (many-to-many relationship)
CREATE TABLE IF NOT EXISTS agent_specializations (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    specialization VARCHAR(100) NOT NULL,
    PRIMARY KEY (user_id, specialization)
);

-- Agent-Client relationships
CREATE TABLE IF NOT EXISTS agent_clients (
    id BIGSERIAL PRIMARY KEY,
    agent_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    taxpayer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    access_level VARCHAR(20) NOT NULL CHECK (access_level IN ('VIEW_ONLY', 'EDIT_IMPORTS', 'FULL_ACCESS')),
    granted_date DATE NOT NULL DEFAULT CURRENT_DATE,
    revoked_date DATE,
    active BOOLEAN NOT NULL DEFAULT true,
    last_access TIMESTAMP,
    UNIQUE(agent_id, taxpayer_id)
);

-- Agent privileges
CREATE TABLE IF NOT EXISTS agent_privileges (
    agent_client_id BIGINT NOT NULL REFERENCES agent_clients(id) ON DELETE CASCADE,
    privilege VARCHAR(100) NOT NULL,
    PRIMARY KEY (agent_client_id, privilege)
);

-- Activity logs for audit trail
CREATE TABLE IF NOT EXISTS activity_logs (
    id BIGSERIAL PRIMARY KEY,
    agent_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    taxpayer_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    action VARCHAR(255) NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    details TEXT
);

-- License applications
CREATE TABLE IF NOT EXISTS license_applications (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    national_id VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    qualifications TEXT,
    experience TEXT,
    background_check_document VARCHAR(500),
    certificate_document VARCHAR(500),
    payment_confirmation_document VARCHAR(500),
    fee_paid BOOLEAN NOT NULL DEFAULT false,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP,
    reviewed_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
    review_notes TEXT,
    generated_license_id VARCHAR(50)
);

-- Notifications
CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(50) NOT NULL CHECK (type IN ('LICENSE_EXPIRY', 'ACCESS_GRANTED', 'ACCESS_REVOKED', 'COMPLIANCE_ALERT', 'APPLICATION_STATUS')),
    title VARCHAR(255) NOT NULL,
    message TEXT,
    read BOOLEAN NOT NULL DEFAULT false,
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Compliance checks
CREATE TABLE IF NOT EXISTS compliance_checks (
    id BIGSERIAL PRIMARY KEY,
    tax_agent_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    check_type VARCHAR(50) NOT NULL CHECK (check_type IN ('ANNUAL_REVIEW', 'COMPLAINT_INVESTIGATION', 'RANDOM_AUDIT')),
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'FAILED')),
    scheduled_date DATE,
    completed_date DATE,
    conducted_by BIGINT REFERENCES users(id) ON DELETE SET NULL,
    findings TEXT,
    compliance_score INTEGER,
    action_required TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tax transactions
CREATE TABLE IF NOT EXISTS tax_transactions (
    id BIGSERIAL PRIMARY KEY,
    taxpayer_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    agent_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    transaction_type VARCHAR(50) NOT NULL CHECK (transaction_type IN ('RETURN_FILED', 'PAYMENT', 'AMENDMENT', 'QUERY')),
    tax_type VARCHAR(100) NOT NULL,
    amount DECIMAL(15,2),
    period VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED')),
    reference_number VARCHAR(100) UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Agent performance metrics
CREATE TABLE IF NOT EXISTS agent_performance_metrics (
    id BIGSERIAL PRIMARY KEY,
    tax_agent_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    period VARCHAR(20) NOT NULL,
    active_clients INTEGER DEFAULT 0,
    transactions_processed INTEGER DEFAULT 0,
    compliance_rate DECIMAL(5,2) DEFAULT 0.0,
    average_response_time INTEGER DEFAULT 0,
    client_satisfaction DECIMAL(3,2) DEFAULT 0.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(tax_agent_id, period)
);

-- Indexes for performance
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_tin ON users(tin);
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_license_id ON users(license_id);
CREATE INDEX IF NOT EXISTS idx_users_license_status ON users(license_status);

CREATE INDEX IF NOT EXISTS idx_agent_clients_agent ON agent_clients(agent_id);
CREATE INDEX IF NOT EXISTS idx_agent_clients_taxpayer ON agent_clients(taxpayer_id);
CREATE INDEX IF NOT EXISTS idx_agent_clients_active ON agent_clients(active);

CREATE INDEX IF NOT EXISTS idx_activity_logs_agent ON activity_logs(agent_id);
CREATE INDEX IF NOT EXISTS idx_activity_logs_taxpayer ON activity_logs(taxpayer_id);
CREATE INDEX IF NOT EXISTS idx_activity_logs_timestamp ON activity_logs(timestamp DESC);

CREATE INDEX IF NOT EXISTS idx_license_apps_status ON license_applications(status);
CREATE INDEX IF NOT EXISTS idx_license_apps_submitted ON license_applications(submitted_at DESC);

CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_notifications_read ON notifications(read);

CREATE INDEX IF NOT EXISTS idx_compliance_checks_agent ON compliance_checks(tax_agent_id);
CREATE INDEX IF NOT EXISTS idx_compliance_checks_status ON compliance_checks(status);

CREATE INDEX IF NOT EXISTS idx_tax_transactions_taxpayer ON tax_transactions(taxpayer_id);
CREATE INDEX IF NOT EXISTS idx_tax_transactions_agent ON tax_transactions(agent_id);
CREATE INDEX IF NOT EXISTS idx_tax_transactions_ref ON tax_transactions(reference_number);

-- Useful views
CREATE OR REPLACE VIEW active_agents_summary AS
SELECT 
    u.id,
    u.full_name,
    u.email,
    u.license_id,
    u.license_expiry,
    u.region,
    u.rating,
    COUNT(DISTINCT ac.id) as client_count,
    u.violations
FROM users u
LEFT JOIN agent_clients ac ON u.id = ac.agent_id AND ac.active = true
WHERE u.role = 'AGENT' AND u.license_status = 'ACTIVE'
GROUP BY u.id;

CREATE OR REPLACE VIEW expiring_licenses AS
SELECT 
    id,
    full_name,
    email,
    license_id,
    license_expiry,
    (license_expiry - CURRENT_DATE) as days_until_expiry
FROM users
WHERE role = 'AGENT' 
  AND license_status = 'ACTIVE'
  AND license_expiry <= CURRENT_DATE + INTERVAL '30 days'
ORDER BY license_expiry;

-- Sample data (optional - comment out if using DataInitializer)
-- INSERT INTO users (email, password, full_name, role, active) VALUES
-- ('admin@rra.gov.rw', '$2a$10$...', 'Admin User', 'ADMIN', true);
