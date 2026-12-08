#set document(
  title: "CSE 513B: Database Design — Use Case 8.1 (Organisation Registration)",
  author: "MT2026114",
)

#set page(
  paper: "a4",
  margin: (x: 18mm, y: 18mm),
  numbering: "1 / 1",
  header: context {
    if counter(page).get().first() > 1 [
      #set text(size: 8.5pt, fill: luma(110))
      #grid(
        columns: (1fr, 1fr),
        align(left)[CSE 513B: Database Design — Use Case 8.1 (MT2026114)],
        align(right)[Deliverable #2],
      )
      #line(length: 100%, stroke: 0.4pt + luma(210))
    ]
  },
)

#set text(font: ("Libertinus Serif", "Linux Libertine", "New Computer Modern"), size: 10pt, fill: rgb("#0f172a"))
#set par(justify: true, leading: 0.58em)
#set heading(numbering: "1.1")

#show heading.where(level: 1): it => {
  v(0.6em)
  text(size: 13pt, weight: "bold", fill: rgb("#1e3a8a"), it)
  v(0.2em)
  line(length: 100%, stroke: 0.8pt + rgb("#dbeafe"))
  v(0.3em)
}

#show heading.where(level: 2): it => {
  v(0.45em)
  text(size: 11pt, weight: "bold", fill: rgb("#1e40af"), it)
  v(0.18em)
}

#let uml_class(title, tag, rows) = block(
  width: 100%,
  stroke: 0.9pt + rgb("#1e3a8a"),
  radius: 4pt,
  clip: true,
)[
  #block(width: 100%, fill: rgb("#1e3a8a"), inset: (x: 8pt, y: 5pt))[
    #grid(
      columns: (1fr, auto),
      text(fill: white, weight: "bold", size: 9.5pt, title),
      text(fill: rgb("#bfdbfe"), size: 8pt, tag),
    )
  ]
  #block(width: 100%, fill: white, inset: (x: 8pt, y: 6pt))[
    #set text(font: ("DejaVu Sans Mono", "Consolas", "Liberation Mono"), size: 8.2pt)
    #set par(leading: 0.45em, justify: false)
    #rows.join(linebreak())
  ]
]

#let sql_box(title, code_text) = block(
  width: 100%,
  stroke: 0.6pt + rgb("#cbd5e1"),
  radius: 4pt,
  clip: true,
)[
  #block(width: 100%, fill: rgb("#f1f5f9"), inset: (x: 8pt, y: 5pt))[
    #text(weight: "bold", size: 9pt, fill: rgb("#1e3a8a"), title)
  ]
  #block(width: 100%, fill: rgb("#fafafa"), inset: 8pt)[
    #set text(font: ("DejaVu Sans Mono", "Consolas", "Liberation Mono"), size: 8pt)
    #raw(code_text, lang: "sql", block: true)
  ]
]

// ============================================================================
// Header Banner
// ============================================================================
#block(
  width: 100%,
  fill: rgb("#0f172a"),
  radius: 6pt,
  inset: 14pt,
)[
  #text(size: 8.5pt, weight: "bold", tracking: 0.08em, fill: rgb("#93c5fd"))[
    CSE 513B — ENTERPRISE SOFTWARE DEVELOPMENT • DELIVERABLE #2 (SINGLE PDF)
  ]
  #v(0.25em)
  #text(size: 16pt, weight: "bold", fill: white)[
    Database Design: Use Case 8.1 — Organisation Registration
  ]
  #v(0.25em)
  #text(size: 9.5pt, fill: rgb("#cbd5e1"))[
    Roll No: `MT2026114` • Repository: `https://github.com/vyaykumar/Academic-ERP-8.1`
  ]
]

// ============================================================================
= Conceptual Design (UML Class Diagram)

Following Deliverable #2(a), only the 5 domain classes required for *Use Case 8.1 (Organisation Registration)* and *OAuth RBAC* are modeled below (`Departments`, `Employees`, `Users`, `Organisations`, `Organisation_HR`), excluding unrelated Academic ERP modules.

#v(0.3em)

#grid(
  columns: (1fr, 0.25fr, 1fr),
  gutter: 4pt,
  align: top,
  [
    #uml_class("Departments", "UML Core", (
      "PK  department_id : Long",
      "UK  name          : String (unique)",
      "    capacity      : Integer (> 0)",
    ))
    #align(center)[
      #text(size: 8.5pt, fill: rgb("#475569"))[1  --- *employs* --->  0..\*]
    ]
    #uml_class("Employees", "UML Core", (
      "PK  employee_id     : Long",
      "    first_name      : String",
      "    last_name       : String",
      "UK  email           : String (unique)",
      "    title           : String",
      "    photograph_path : String?",
      "FK  department_id   : Long",
    ))
    #align(center)[
      #text(size: 8.5pt, fill: rgb("#475569"))[0..1  <-- *maps login* -->  0..1]
    ]
    #uml_class("Users", "OAuth RBAC", (
      "PK  id          : Long",
      "UK  email       : String (unique)",
      "    full_name   : String",
      "    role        : Role {ADMIN, USER}",
      "FK? employee_id : Long (nullable)",
      "    created_at  : Timestamp",
    ))
  ],
  [
    #v(7.5em)
    #align(center)[
      #text(size: 8pt, style: "italic", fill: rgb("#1d4ed8"))[
        ADMIN: CRUD \
        USER: View
      ]
      #v(0.2em)
      #line(length: 100%, stroke: (dash: "dashed", paint: rgb("#3b82f6")))
    ]
  ],
  [
    #uml_class("Organisations", "UML Core", (
      "PK  id      : Long",
      "UK  name    : String (unique)",
      "    address : String",
    ))
    #align(center)[
      #text(size: 8.5pt, fill: rgb("#475569"))[1  --- *has HR contacts* --->  1..\*]
    ]
    #uml_class("Organisation_HR", "UML Core", (
      "PK  id              : Long",
      "    first_name      : String",
      "    last_name       : String",
      "    email           : String",
      "    contact_number  : String",
      "FK  organisation_id : Long",
    ))
    #v(0.6em)
    #block(
      width: 100%,
      fill: rgb("#f8fafc"),
      stroke: (left: 2.5pt + rgb("#1e3a8a")),
      inset: 8pt,
      radius: 3pt,
    )[
      #text(weight: "bold", size: 9pt, fill: rgb("#1e3a8a"))[Integrity & Business Rules]
      #set text(size: 8.5pt)
      - Each `Organisation` requires at least 1 HR contact (`1..*`).
      - Deleting an `Organisation` cascades deletion to its `Organisation_HR` rows.
      - Organisation names are unique (case-insensitive -> `409 Conflict`).
      - HR emails are unique within an organisation (`UNIQUE (organisation_id, email)`).
      - Employees in `Outreach` (or emails in `ADMIN_EMAILS`) get `ADMIN`; others get `USER`.
    ]
  ],
)

#pagebreak()

// ============================================================================
= Logical Design (3NF Object-Relational Mapping)

All 5 classes map 1-to-1 to relational tables in **Third Normal Form (3NF)** using surrogate `BIGINT AUTO_INCREMENT` primary keys.

#table(
  columns: (1.05fr, 0.85fr, 1.85fr, 1.75fr),
  inset: 6pt,
  stroke: 0.5pt + rgb("#cbd5e1"),
  fill: (_, y) => if y == 0 { rgb("#1e3a8a") } else if calc.odd(y) { rgb("#f8fafc") } else { white },
  table.header(
    text(fill: white, weight: "bold")[Table / Entity],
    text(fill: white, weight: "bold")[Primary Key],
    text(fill: white, weight: "bold")[Attributes -> Columns & Types],
    text(fill: white, weight: "bold")[Foreign Keys & Constraints],
  ),
  [`departments` (`Department`)], [`department_id`], [`name VARCHAR(100) NOT NULL`, `capacity INT NOT NULL`], [`UNIQUE (name)`, `CHECK (capacity > 0)`],
  [`employees` (`Employee`)], [`employee_id`], [`first_name`, `last_name VARCHAR(100)`, `email VARCHAR(150)`, `title VARCHAR(100)`, `photograph_path VARCHAR(255)`], [`UNIQUE (email)`, `FK department_id -> departments` (`ON UPDATE CASCADE, ON DELETE RESTRICT`)],
  [`users` (`UserAccount`)], [`id`], [`email VARCHAR(150)`, `full_name VARCHAR(150)`, `role VARCHAR(20)`, `created_at TIMESTAMP`], [`UNIQUE (email)`, `CHECK (role IN ('ADMIN','USER'))`, `FK employee_id -> employees` (`ON DELETE SET NULL`)],
  [`organisations` (`Organisation`)], [`id`], [`name VARCHAR(150) NOT NULL`, `address VARCHAR(500) NOT NULL`], [`UNIQUE (name)`, `INDEX idx_organisations_name (name)`],
  [`organisation_hr` (`OrganisationHr`)], [`id`], [`first_name`, `last_name VARCHAR(100)`, `email VARCHAR(150)`, `contact_number VARCHAR(30)`], [`FK organisation_id -> organisations(id)` (`ON UPDATE CASCADE, ON DELETE CASCADE`), `UNIQUE (organisation_id, email)`],
)

== Normalization & OR-Mapping Notes
1. **1NF (Atomicity):** Every attribute stores a single atomic value (`first_name`, `last_name`, `email`, `contact_number` separated).
2. **2NF (Full Key Dependency):** Every table uses a single-column surrogate key (`id` / `department_id` / `employee_id`), eliminating partial key dependencies.
3. **3NF (No Transitive Dependencies):** Department details live exclusively in `departments` (referenced via `employees.department_id`), and organisation metadata lives exclusively in `organisations` (referenced via `organisation_hr.organisation_id`).
4. **Composition & Optional OAuth Link:** `organisations` -> `organisation_hr` uses `ON DELETE CASCADE` + JPA `orphanRemoval = true`, whereas `users.employee_id` is nullable (`ON DELETE SET NULL`) so external Google `USER` accounts can authenticate without pre-existing employee rows.

#pagebreak()

// ============================================================================
= Implementation Design (Split SQL Scripts)

Following class best practices, DDL table creation, constraints/indexes, and seed data are separated into three scripts inside `db/`:

#sql_box("db/create_org.sql — Table Definitions", "CREATE DATABASE IF NOT EXISTS academic_erp_org;
USE academic_erp_org;

CREATE TABLE IF NOT EXISTS departments (
    department_id BIGINT NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    capacity      INT NOT NULL,
    PRIMARY KEY (department_id)
);

CREATE TABLE IF NOT EXISTS employees (
    employee_id     BIGINT NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    title           VARCHAR(100) NOT NULL,
    photograph_path VARCHAR(255) NULL,
    department_id   BIGINT NOT NULL,
    PRIMARY KEY (employee_id)
);

CREATE TABLE IF NOT EXISTS users (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    email       VARCHAR(150) NOT NULL,
    full_name   VARCHAR(150) NOT NULL,
    role        VARCHAR(20) NOT NULL,
    employee_id BIGINT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS organisations (
    id      BIGINT NOT NULL AUTO_INCREMENT,
    name    VARCHAR(150) NOT NULL,
    address VARCHAR(500) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS organisation_hr (
    id              BIGINT NOT NULL AUTO_INCREMENT,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(150) NOT NULL,
    contact_number  VARCHAR(30) NOT NULL,
    organisation_id BIGINT NOT NULL,
    PRIMARY KEY (id)
);")

#v(0.4em)

#sql_box("db/alter_org.sql — Foreign Keys, Unique Keys, Check Constraints & Indexes", "USE academic_erp_org;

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

ALTER TABLE organisation_hr
    ADD CONSTRAINT fk_hr_organisation
        FOREIGN KEY (organisation_id) REFERENCES organisations (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    ADD CONSTRAINT uq_hr_org_email UNIQUE (organisation_id, email);

CREATE INDEX idx_organisations_name ON organisations (name);
CREATE INDEX idx_hr_org_id ON organisation_hr (organisation_id);
CREATE INDEX idx_hr_email ON organisation_hr (email);")

#pagebreak()

#sql_box("db/insert_org.sql — Seed Reference Data", "USE academic_erp_org;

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
    (5, 'Sneha', 'Iyer', 'sneha.iyer@atlassian.example.com', '+91-9611223344', 4);")
