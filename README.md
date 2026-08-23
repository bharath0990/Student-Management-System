# 🎓 Student Management System

A high-performance desktop application built using **Java (Swing)**, **JDBC**, and **MySQL** for comprehensive student record management, featuring secure user authentication with **salted PBKDF2 hashing**.

---

## 📸 Screenshots & Visual Preview

### 🔐 Login & Registration Interface
The initial authentication screen provides secure account creation and login with input validation and user feedback.

![Login & Authentication Preview](docs/images/login_preview.jpg)

### 📊 Dashboard & Student Record Management
The main dashboard features a sidebar form for CRUD operations and a dynamic table supporting real-time search, column sorting, and instant record updates.

![Dashboard Preview](docs/images/dashboard_preview.jpg)

---

## ✨ Features

- 🔒 **Secure Authentication**: User accounts with passwords hashed using **PBKDF2 (HMAC-SHA256)** and unique 16-byte random salts.
- 📋 **Complete Student CRUD**: Add, update, view, and delete student records with full validation.
- 🔍 **Multi-Field Search**: Real-time filtering by ID, roll number, student name, email, course, phone, or address.
- 🛡️ **Defensive Input Validation**: Validates roll numbers, email syntax, 10-digit phone numbers, and study years (1-5).
- 🎨 **Modern Swing UI**: Styled custom UI controls, Nimbus look-and-feel, and smooth responsive table navigation.
- 🏗️ **Layered Architecture**: Clean separation between Entity Models, Data Access Objects (DAO), Service Layer, and UI.

---

## 🏗️ System Architecture

```mermaid
graph TD
    UI[Swing UI Layer<br>LoginFrame & StudentManagementUI] -->|Invokes| SVC[Service Layer<br>AuthService & StudentService]
    SVC -->|Validates & Coordinates| DAO[DAO Layer<br>UserDAO & StudentDAO]
    DAO -->|Executes SQL via| DBConn[JDBC Helper<br>DBConnection & DatabaseConfig]
    DBConn -->|Connects to| MySQL[(MySQL Database<br>student_management)]
```

---

## 🛠️ Technology Stack

| Component | Technology |
| :--- | :--- |
| **Language** | Java 11+ |
| **UI Framework** | Java Swing / AWT (Nimbus Look & Feel) |
| **Database** | MySQL 8.x |
| **Persistence** | JDBC (Java Database Connectivity) |
| **Security** | PBKDF2WithHmacSHA256 (65,536 iterations, 16-byte salt) |
| **Build Tool** | Apache Maven |

---

## 📁 Project Directory Structure

```
Student Management System/
├── database/
│   ├── schema.sql              # Database setup & seed data
│   └── users.sql               # Standalone users table migration script
├── docs/
│   └── images/                 # Screenshot previews & documentation assets
│       ├── login_preview.jpg
│       └── dashboard_preview.jpg
├── src/
│   └── main/
│       ├── java/com/sms/
│       │   ├── Main.java                # Application entry point
│       │   ├── dao/
│       │   │   ├── StudentDAO.java      # Student JDBC operations
│       │   │   └── UserDAO.java         # User account JDBC operations
│       │   ├── db/
│       │   │   ├── DBConnection.java    # Connection factory with driver loading
│       │   │   └── DatabaseConfig.java  # Properties loader & parameter trimmer
│       │   ├── model/
│       │   │   ├── Student.java         # Student entity model
│       │   │   └── User.java            # User entity model
│       │   ├── security/
│       │   │   └── PasswordHasher.java  # PBKDF2 hash & salt security
│       │   ├── service/
│       │   │   ├── AuthService.java     # Registration & authentication rules
│       │   │   └── StudentService.java  # Business logic & input validation
│       │   └── ui/
│       │       ├── LoginFrame.java         # CardLayout login/register window
│       │       └── StudentManagementUI.java # Main desktop dashboard window
│       └── resources/
│           └── config.properties        # Database URL & credentials
└── pom.xml                             # Maven build configuration
```

---

## ⚙️ Prerequisites

Before building and running the project, ensure you have:
1. **JDK 11** or higher installed (`java -version`).
2. **Apache Maven** installed (`mvn -version`).
3. **MySQL Server 8.x** running locally on port `3306`.

---

## 🚀 Quick Start Guide

### 1. Set Up Database

Open Command Prompt or PowerShell and execute `database/schema.sql`:

```cmd
mysql -u root -p < database/schema.sql
```

*Or execute the contents of [`database/schema.sql`](file:///d:/Student%20Management%20System/database/schema.sql) using MySQL Workbench.*

### 2. Configure Database Credentials

Edit [`src/main/resources/config.properties`](file:///d:/Student%20Management%20System/src/main/resources/config.properties) to match your local MySQL username and password:

```properties
db.url=jdbc:mysql://localhost:3306/student_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=your_mysql_password
```

### 3. Build & Run the Application

Navigate to the project root directory:

```cmd
cd /d "D:\Student Management System"
```

#### Compile the Code:
```cmd
mvn clean compile
```

#### Run via Maven:
```cmd
mvn exec:java
```

#### Alternatively, Package & Run JAR:
```cmd
mvn clean package
java -jar target/student-management-system-1.0.0.jar
```

---

## 📝 License

This project is open-source and available under the **MIT License**.
