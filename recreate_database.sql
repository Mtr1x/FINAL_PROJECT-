-- SecureVault Database Recreation Script
-- Run this after deleting the database

-- Drop database if it exists (for fresh start)
DROP DATABASE IF EXISTS securevault;

-- Create fresh database
CREATE DATABASE securevault;

-- Use the database
USE securevault;

-- Create users table
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    middle_name VARCHAR(60) NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    age INT NULL,
    address VARCHAR(255) NULL,
    contact_info VARCHAR(120) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_email ON users(email);
CREATE INDEX idx_created_at ON users(created_at);

-- Show database and table info
SHOW DATABASES;
SHOW TABLES;
DESCRIBE users;

-- Success message
SELECT 'SecureVault database created successfully!' as status;
