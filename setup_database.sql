-- SecureVault Database Setup
-- Run this in MySQL after starting the server

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS securevault;

-- Use the database
USE securevault;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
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

-- Show table structure
DESCRIBE users;
