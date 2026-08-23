CREATE DATABASE IF NOT EXISTS student_management
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE student_management;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    salt VARCHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    course VARCHAR(80) NOT NULL,
    year_of_study TINYINT NOT NULL,
    gender VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT IGNORE INTO students (roll_number, full_name, email, phone, course, year_of_study, gender, address)
VALUES
    ('CS2024001', 'Aarav Sharma', 'aarav.sharma@college.edu', '9876543210', 'Computer Science', 2, 'Male', 'Hyderabad'),
    ('CS2024002', 'Diya Patel', 'diya.patel@college.edu', '9876543211', 'Information Technology', 1, 'Female', 'Ahmedabad'),
    ('EC2024003', 'Rohan Mehta', 'rohan.mehta@college.edu', '9876543212', 'Electronics', 3, 'Male', 'Pune');
