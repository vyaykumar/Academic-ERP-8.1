-- ============================================================================
-- Academic ERP - Use Case 8.1: Organisation Registration
-- Script 3/3: Seed Data (insert_org.sql)
-- ============================================================================

USE academic_erp_org;

-- Clear child tables first (safe for re-seeding)
DELETE FROM organisation_hr;
DELETE FROM organisations;
DELETE FROM users;
DELETE FROM employees;
DELETE FROM departments;

INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Outreach', 15),
    (2, 'Admin', 20),
    (3, 'Accounts', 12);

INSERT INTO employees
    (employee_id, first_name, last_name, email, title, photograph_path, department_id)
VALUES
    (1, 'Ananya', 'Verma', 'outreach.admin@iiitb.ac.in',
     'Outreach Coordinator', '/photos/employees/ananya.jpg', 1),
    (2, 'Rohan', 'Mehta', 'user.viewer@iiitb.ac.in',
     'Accounts Executive', '/photos/employees/rohan.jpg', 3);

-- RBAC accounts (replace emails via ADMIN_EMAILS or Google OAuth sign-in)
INSERT INTO users (id, email, full_name, role, employee_id) VALUES
    (1, 'outreach.admin@iiitb.ac.in', 'Ananya Verma (Outreach)', 'ADMIN', 1),
    (2, 'user.viewer@iiitb.ac.in', 'Rohan Mehta (Viewer)', 'USER', 2);

INSERT INTO organisations (id, name, address) VALUES
    (1, 'Google India Pvt Ltd', 'Bagmane Constellation Business Park, Bengaluru 560048'),
    (2, 'NVIDIA Graphics', 'Manyata Embassy Business Park, Nagawara, Bengaluru 560045'),
    (3, 'Qualcomm India', 'Whitefield Main Road, Bengaluru 560066'),
    (4, 'Atlassian India', 'Embassy TechVillage, Outer Ring Road, Bengaluru 560103');

INSERT INTO organisation_hr
    (id, first_name, last_name, email, contact_number, organisation_id)
VALUES
    (1, 'Meera', 'Nair', 'meera.nair@google.example.com', '+91-9845011223', 1),
    (2, 'Vikram', 'Rao', 'vikram.rao@google.example.com', '+91-9845099887', 1),
    (3, 'Priya', 'Kulkarni', 'priya.k@nvidia.example.com', '+91-9900112233', 2),
    (4, 'Arjun', 'Desai', 'arjun.d@qualcomm.example.com', '+91-9740055667', 3),
    (5, 'Sneha', 'Iyer', 'sneha.iyer@atlassian.example.com', '+91-9611223344', 4);
