# Database Setup Guide - Password Reset System

## 🚨 **Current Issue: Database Not Found**

The error message shows: `Unknown database 'password_hash_db'`

## 🔧 **Quick Fix - Run Database Setup**

### **Option 1: Using MySQL Command Line**
```bash
# Navigate to project directory
cd c:\Users\322ma\OneDrive\Documents\ProjectHash

# Run the database setup script
mysql -u root < complete_database_setup.sql
```

### **Option 2: Using MySQL Workbench**
1. Open MySQL Workbench
2. Connect to MySQL server (root user, no password)
3. File → Run SQL Script
4. Select `complete_database_setup.sql`
5. Execute the script

### **Option 3: Manual Setup**
```sql
-- Connect to MySQL and run these commands:

CREATE DATABASE IF NOT EXISTS password_hash_db;
USE password_hash_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL DEFAULT '',
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    verification_code VARCHAR(6) NOT NULL,
    temp_password VARCHAR(255) NULL,
    phone_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    FOREIGN KEY (email) REFERENCES users(email) ON DELETE CASCADE,
    UNIQUE KEY unique_email_reset (email)
);

-- Insert test data
INSERT INTO users (email, password, full_name, phone, role) VALUES
('test@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjdIr1dG1OAWA3Uvd.8w5Wj.P5h4N9e', 'Test User', '+1234567890', 'USER'),
('john.doe@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjdIr1dG1OAWA3Uvd.8w5Wj.P5h4N9e', 'John Doe', '+1987654321', 'USER'),
('jane.smith@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMye.IjdIr1dG1OAWA3Uvd.8w5Wj.P5h4N9e', 'Jane Smith', '+1122334455', 'USER');
```

## 📋 **Test Users Created**

After setup, you can test with these accounts:

| Email | Phone Number | Full Name |
|-------|--------------|-----------|
| test@example.com | +1234567890 | Test User |
| john.doe@example.com | +1987654321 | John Doe |
| jane.smith@example.com | +1122334455 | Jane Smith |

**Default password for all test accounts: `password123`**

## 🧪 **Test the Database Connection**

After running the setup script, test the connection:

```bash
java -cp "bin;lib\mysql-connector-j-8.1.0.jar" TestDatabaseConnection
```

**Expected output:**
```
=== Testing Database Connection ===
1. Testing database connection...
✅ Database connection successful!
2. Testing users table...
✅ Found 3 users in database
3. Testing sample user data...
   User: Test User (test@example.com) - Phone: +1234567890
   User: John Doe (john.doe@example.com) - Phone: +1987654321
   User: Jane Smith (jane.smith@example.com) - Phone: +1122334455
4. Testing password reset service...
Email check result: SUCCESS
Message: Email found. Please confirm your phone number.
Phone confirmation result: SUCCESS
Message: [TEMPORARY_PASSWORD_HERE]
=== Database Connection Test Complete ===
✅ All database operations working correctly!
```

## 🚀 **Test the Forget Password System**

Once database is set up:

1. **Run the application:**
   ```bash
   java -cp "bin;lib\mysql-connector-j-8.1.0.jar" App
   ```

2. **Test forget password:**
   - Click "Forgot Password?"
   - Enter: `test@example.com`
   - Enter phone: `+1234567890` (or just `1234567890`)
   - Get temporary password

3. **Check console output:**
   ```
   === EMAIL DEVELOPMENT MODE ===
   To: test@example.com
   Name: Test User
   Temporary Password: Xy9@Kp2#Lm8Q
   ==========================
   ```

## 🔍 **Troubleshooting**

### **MySQL Server Not Running**
```bash
# Start MySQL service (Windows)
net start mysql

# Or restart MySQL
net stop mysql
net start mysql
```

### **Wrong MySQL Credentials**
The system assumes:
- **Username:** `root`
- **Password:** (empty)
- **Port:** `3306`

If your MySQL has different credentials, update the connection in `PasswordResetService.java`:
```java
return DriverManager.getConnection(
    "jdbc:mysql://localhost:3306/password_hash_db", 
    "your_username", 
    "your_password"
);
```

### **Permission Issues**
Make sure the MySQL user has:
- CREATE database permission
- INSERT/UPDATE/SELECT permissions on tables

## ✅ **Verification Checklist**

After setup, verify:
- [ ] Database `password_hash_db` exists
- [ ] Tables `users` and `password_reset_tokens` exist
- [ ] Test users are inserted
- [ ] Database connection test passes
- [ ] Forget password system works with test data

## 🎯 **Next Steps**

Once database is working:
1. **Test all forget password steps**
2. **Verify email/phone validation**
3. **Test temporary password generation**
4. **Test password change functionality**

**The password reset system will be fully functional once the database is set up!** 🚀
