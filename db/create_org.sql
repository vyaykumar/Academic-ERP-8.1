-- ============================================================================
-- Academic ERP - Use Case 8.1: Organisation Registration
-- Script 1/3: DDL Table Definitions (create_org.sql)
-- Follows ESD class best practices: separate table creation from constraints/seeds
-- ============================================================================

CREATE DATABASE IF NOT EXISTS academic_erp_org;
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
);
