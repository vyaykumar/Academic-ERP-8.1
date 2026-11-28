-- ============================================================================
-- Academic ERP - Use Case 8.1: Organisation Registration
-- Script 2/3: Foreign Keys, Unique Keys, Check Constraints & Indexes (alter_org.sql)
-- ============================================================================

USE academic_erp_org;

-- Unique & domain constraints
ALTER TABLE departments
    ADD CONSTRAINT uq_departments_name UNIQUE (name),
    ADD CONSTRAINT chk_departments_capacity CHECK (capacity > 0);

ALTER TABLE employees
    ADD CONSTRAINT uq_employees_email UNIQUE (email),
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT;

ALTER TABLE users
    ADD CONSTRAINT uq_users_email UNIQUE (email),
    ADD CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'USER')),
    ADD CONSTRAINT fk_users_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL;

ALTER TABLE organisations
    ADD CONSTRAINT uq_organisations_name UNIQUE (name);

-- Deleting an organisation cascades cleanly to its HR contacts
ALTER TABLE organisation_hr
    ADD CONSTRAINT fk_hr_organisation
        FOREIGN KEY (organisation_id) REFERENCES organisations (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT uq_hr_org_email UNIQUE (organisation_id, email);

-- Search & lookup indexes
CREATE INDEX idx_organisations_name ON organisations (name);
CREATE INDEX idx_hr_org_id ON organisation_hr (organisation_id);
CREATE INDEX idx_hr_email ON organisation_hr (email);
