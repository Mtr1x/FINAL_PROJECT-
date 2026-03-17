-- Complete Database Setup for Password Reset System
-- This script creates the database, tables, and sample data

-- Create the database if it doesn't exist
CREATE DATABASE IF NOT EXISTS password_hash_db;

-- Use the database
USE password_hash_db;

-- Create users table if it doesn't exist
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL DEFAULT '',
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes for performance
    INDEX idx_email (email),
    INDEX idx_phone (phone),
    INDEX idx_role (role)
);

-- Create password reset tokens table
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    verification_code VARCHAR(6) NOT NULL,
    temp_password VARCHAR(255) NULL,
    phone_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign key relationship with users table
    FOREIGN KEY (email) REFERENCES users(email) ON DELETE CASCADE,
    
    -- Unique constraint to ensure one active reset per email
    UNIQUE KEY unique_email_reset (email),
    
    -- Index for performance
    INDEX idx_email (email),
    INDEX idx_expires_at (expires_at),
    INDEX idx_verification_code (verification_code)
);

-- Insert sample test data
-- Clear existing data first
DELETE FROM password_reset_tokens;
DELETE FROM users;

-- Insert test users with phone numbers
INSERT INTO users (email, password, full_name, phone, role, created_at) VALUES
('test@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjdIr1dG1OAWA3Uvd.8w5Wj.P5h4N9e', 'Test User', '+1234567890', 'USER', NOW()),
('john.doe@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjdIr1dG1OAWA3Uvd.8w5Wj.P5h4N9e', 'John Doe', '+1987654321', 'USER', NOW()),
('jane.smith@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjdIr1dG1OAWA3Uvd.8w5Wj.P5h4N9e', 'Jane Smith', '+1122334455', 'USER', NOW()),
('admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjdIr1dG1OAWA3Uvd.8w5Wj.P5h4N9e', 'Admin User', '+1555666777', 'ADMIN', NOW());

-- Note: The password hashes above are for "password123"
-- In a real application, you would use proper password hashing

-- Show the created data
SELECT 'Users table:' as info;
SELECT id, email, full_name, phone, role, created_at FROM users;

SELECT 'Password reset tokens table:' as info;
SELECT * FROM password_reset_tokens;

-- Database setup complete
SELECT 'Database setup complete!' as status;
