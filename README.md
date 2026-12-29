# 🏥 Hospital Management System (Core Java + JDBC + MySQL + Web Portal)

A complete **Hospital Management System** developed using **Core Java**, **JDBC**, and **MySQL**, featuring both a **Console Application** and a **Built-in Java HTTP Web Dashboard**.

## 🚀 Key Features
- **Patient Management:** Register new patients, view patient directory, search patients, and delete records.
- **Doctor Directory:** View available specialist doctors and their departments.
- **Appointment Scheduling:** Book doctor appointments with real-time availability validation and relational mapping.
- **Interactive Web Portal:** Built-in `HttpServer` serving a responsive HTML/CSS dashboard (`http://localhost:8080`).

## 🛠️ Tech Stack
- **Language:** Java (JDK)
- **Database:** MySQL 8.0
- **Connectivity:** JDBC (`mysql-connector-j`)
- **Frontend (Web Mode):** HTML5, CSS3, JavaScript

## ⚙️ How to Run
1. Execute `database.sql` in MySQL to create the `hospital` database and tables.
2. Add `mysql-connector-j` JAR to your project dependencies in IntelliJ IDEA.
3. Update your MySQL password in `HospitalManagementSystem.java` / `HospitalWebApp.java`.
4. Run `HospitalWebApp.java` and open `http://localhost:8080` in your browser.
