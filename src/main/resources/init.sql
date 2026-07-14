-- =====================================================
-- Employee Management System - Database Setup Script
-- =====================================================

-- Create database
CREATE DATABASE IF NOT EXISTS employee_management;
USE employee_management;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Create employees table
CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    department VARCHAR(100) NOT NULL,
    position VARCHAR(100) NOT NULL,
    salary DECIMAL(12, 2) NOT NULL,
    date_of_joining DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample admin user (password: admin123, BCrypt encoded)
INSERT INTO users (username, password, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN')
ON DUPLICATE KEY UPDATE username = username;

-- Insert sample employees
INSERT INTO employees (name, email, department, position, salary, date_of_joining) VALUES
('Rahul Sharma', 'rahul.sharma@company.com', 'Engineering', 'Senior Developer', 95000.00, '2022-01-15'),
('Priya Patel', 'priya.patel@company.com', 'Engineering', 'Tech Lead', 120000.00, '2021-06-01'),
('Amit Kumar', 'amit.kumar@company.com', 'HR', 'HR Manager', 85000.00, '2020-03-10'),
('Sneha Reddy', 'sneha.reddy@company.com', 'Finance', 'Financial Analyst', 78000.00, '2023-02-20'),
('Vikram Singh', 'vikram.singh@company.com', 'Marketing', 'Marketing Manager', 92000.00, '2021-11-08')
ON DUPLICATE KEY UPDATE email = email;
