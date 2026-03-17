-- Password Reset Tokens Table
-- This table stores verification codes and temporary passwords for password reset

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

-- Add phone column to users table if it doesn't exist
ALTER TABLE users 
ADD COLUMN IF NOT EXISTS phone VARCHAR(20) NOT NULL DEFAULT '',
ADD INDEX IF NOT EXISTS idx_phone (phone);

-- Sample data for testing (optional)
-- INSERT INTO users (email, password, full_name, phone, role, created_at) VALUES
-- ('test@example.com', 'hashed_password_here', 'Test User', '+1234567890', 'USER', NOW());

-- Cleanup expired tokens (run this periodically)
-- DELETE FROM password_reset_tokens WHERE expires_at < NOW();
