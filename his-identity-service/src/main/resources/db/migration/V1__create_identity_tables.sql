-- ============================================================
-- Ramathibodi HIS – Identity Service
-- Migration: V1__create_identity_tables.sql
-- ============================================================

CREATE TABLE his_roles (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE his_permissions (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    resource    VARCHAR(50)  NOT NULL,
    action      VARCHAR(20)  NOT NULL
);

CREATE TABLE his_users (
    id                       BIGSERIAL PRIMARY KEY,
    username                 VARCHAR(50)  NOT NULL UNIQUE,
    employee_id              VARCHAR(20)  UNIQUE,
    password_hash            TEXT         NOT NULL,
    first_name               VARCHAR(100) NOT NULL,
    last_name                VARCHAR(100) NOT NULL,
    first_name_th            VARCHAR(100),
    last_name_th             VARCHAR(100),
    email                    VARCHAR(150) NOT NULL,
    phone                    VARCHAR(20),
    department_code          VARCHAR(50),
    license_number           VARCHAR(10),
    status                   VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    password_change_required BOOLEAN      DEFAULT FALSE,
    last_login_at            TIMESTAMPTZ,
    failed_login_attempts    INT          DEFAULT 0,
    locked_until             TIMESTAMPTZ,
    version                  BIGINT       DEFAULT 0,
    created_at               TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMPTZ
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL REFERENCES his_users(id),
    role_id BIGINT NOT NULL REFERENCES his_roles(id),
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permissions (
    role_id       BIGINT NOT NULL REFERENCES his_roles(id),
    permission_id BIGINT NOT NULL REFERENCES his_permissions(id),
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE audit_log (
    id               BIGSERIAL PRIMARY KEY,
    performed_by     VARCHAR(50)  NOT NULL,
    performed_by_role VARCHAR(50),
    patient_hn       VARCHAR(20),
    resource_type    VARCHAR(50)  NOT NULL,
    resource_id      VARCHAR(100),
    action           VARCHAR(20)  NOT NULL,
    ip_address       VARCHAR(45),
    user_agent       VARCHAR(255),
    request_details  TEXT,
    result_status    VARCHAR(20),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_user_email       ON his_users (email);
CREATE INDEX idx_audit_user       ON audit_log (performed_by);
CREATE INDEX idx_audit_patient    ON audit_log (patient_hn);
CREATE INDEX idx_audit_created    ON audit_log (created_at);
CREATE INDEX idx_audit_resource   ON audit_log (resource_type, resource_id);

-- Seed default roles
INSERT INTO his_roles (name, description) VALUES
    ('ROLE_DOCTOR',         'Licensed physician with full clinical order authority'),
    ('ROLE_NURSE',          'Registered nurse with clinical documentation access'),
    ('ROLE_PHARMACIST',     'Licensed pharmacist with dispensing authority'),
    ('ROLE_RECEPTIONIST',   'Front-desk staff for patient registration and appointments'),
    ('ROLE_LAB_TECHNICIAN', 'Laboratory staff for specimen handling and result posting'),
    ('ROLE_WARD_CLERK',     'Ward administration staff'),
    ('ROLE_BILLING_STAFF',  'Revenue cycle and billing staff'),
    ('ROLE_RADIOLOGY_TECH', 'Radiology technologist'),
    ('ROLE_ADMIN',          'System administrator with full access'),
    ('ROLE_AUDITOR',        'Read-only access to audit trails and reports'),
    ('ROLE_PATIENT',        'Patient self-service portal access'),
    ('ROLE_SYSTEM',         'Internal system-to-system communication role');

COMMENT ON TABLE audit_log IS 'Clinical audit trail – retained for PDPA compliance and hospital accreditation';
COMMENT ON TABLE his_users IS 'HIS user accounts for all clinical and administrative staff';
