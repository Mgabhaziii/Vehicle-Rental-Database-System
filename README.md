# Mgabhazi Vehicle Rentals — Management System

---

## Project Overview

A full-stack Java + MySQL database application built for **Mgabhazi Vehicle Rentals**.
The system provides two separate portals — a **Customer Portal** for browsing and booking vehicles, and a **Staff Portal** for managing the fleet, customers, rentals, and generating operational reports.

---

## Project Structure

```
CAR RENTAL PROJECT/
│
├── Database/
│   └── vrms_database.sql          ← Full MySQL schema, stored procedures,
│                                     triggers, and sample data
│
├── Java Frontend/
│   ├── lib/                       ← Place MySQL JDBC driver here (not committed)
│   ├── out/                       ← Compiled .class files (auto-generated)
│   ├── src/
│   │   └── vrms/
│   │       ├── Main.java          ← Application entry point
│   │       ├── dao/               ← Database access layer
│   │       │   ├── AuthDAO.java
│   │       │   ├── CustomerDAO.java
│   │       │   ├── VehicleDAO.java
│   │       │   ├── RentalDAO.java
│   │       │   └── ReportDAO.java
│   │       ├── model/             ← Data models
│   │       │   ├── Customer.java
│   │       │   ├── Vehicle.java
│   │       │   └── Rental.java
│   │       ├── ui/                ← All GUI screens
│   │       │   ├── UITheme.java
│   │       │   ├── LandingScreen.java
│   │       │   ├── LoginScreen.java
│   │       │   ├── RegisterScreen.java
│   │       │   ├── CustomerDashboard.java
│   │       │   ├── StaffDashboard.java
│   │       │   ├── CustomerPanel.java
│   │       │   ├── VehiclePanel.java
│   │       │   ├── RentalPanel.java
│   │       │   ├── Report1Panel.java
│   │       │   ├── Report2Panel.java
│   │       │   └── Report3Panel.java
│   │       └── util/              ← Utilities
│   │           ├── DBConnection.java
│   │           └── Session.java
│   ├── build.bat                  ← Windows build & run script
│   └── build.sh                   ← Linux/macOS build & run script
│
├── .gitignore
├── db.properties                  ← Database credentials (NOT committed)
├── db.properties.example          ← Safe template to share credentials format
└── README.md
```

---

## Setup Instructions

### 1. Clone the repository
```bash
git clone https://github.com/Mgabhaziii/Vehicle-Rental-Database-System.git
cd Vehicle-Rental-Database-System
```

### 2. Set up the database
Open MySQL Workbench (or any MySQL client) and run:
```
Database/vrms_database.sql
```
This creates the `vrms` database, all tables, stored procedures, triggers, and loads sample data.

### 3. Configure database credentials
Copy the example credentials file:
```
cp db.properties.example db.properties
```
Then open `db.properties` and fill in your MySQL details:
```
db.url=jdbc:mysql://localhost:3306/vrms?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=YOUR_PASSWORD_HERE
```

> **Important:** `db.properties` is listed in `.gitignore` and will never be committed.

### 4. Add the MySQL JDBC driver
Download the MySQL Connector/J from:
https://dev.mysql.com/downloads/connector/j/

Place the `.jar` file (e.g. `mysql-connector-j-9.6.0.jar`) into:
```
Java Frontend/lib/
```

### 5. Build and run

**Windows:**
```
cd "Java Frontend"
build.bat
```

**Linux / macOS:**
```bash
cd "Java Frontend"
chmod +x build.sh
./build.sh
```

---

## Application Features

### Customer Portal
| Feature | Description |
|---|---|
| Browse & Book | Filter vehicles by type and daily rate, see estimated cost, confirm booking |
| My Rentals | View full rental history with colour-coded status |
| My Invoices | View payment history and make installment payments |
| Promotions | Browse active and expired promotions with discount rates |
| Create Account | Self-register directly from the login screen |

### Staff Portal
| Feature | Description |
|---|---|
| Vehicle Fleet | Add new vehicles to the fleet (instantly bookable by customers), full CRUD |
| Rentals | Create rentals via stored procedure, process late returns with auto-penalty |
| Customers | Full CRUD for Individual, Corporate, and VIP customers with subtype detail |
| Report 1 | Top revenue-generating customers with rental and vehicle breakdown |
| Report 2 | Branch performance — revenue, agent count, and average per-agent contribution |
| Report 3 | Fleet financials — maintenance cost vs. rental revenue, net contribution per vehicle |

---

## Database Design

| Detail | Value |
|---|---|
| Total tables | 18+ |
| Supertype/subtype hierarchies | 3 (Customer, Vehicle) |
| Stored procedures | 2 (`sp_create_rental`, `sp_process_late_return`) |
| Triggers | 2 (`trg_after_rental_insert`, `trg_before_vehicle_delete`) |
| Normalisation | 3NF throughout |
| CHECK constraints | Applied to 50%+ of columns |

---

## Demo Login Credentials

| Role | Username | Password |
|---|---|---|
| Customer | `john.smith` | `pass123` |
| Customer (VIP) | `emily.d` | `pass123` |
| Corporate | `acmecorp` | `corp456` |
| Staff (Agent) | `thabo.m` | `staff123` |
| Staff (Manager) | `ravi.n` | `staff123` |
| Staff (Admin) | `megan.p` | `staff123` |

---

## Technologies Used

- **Java** (Swing GUI)
- **MySQL 8.0**
- **JDBC** (MySQL Connector/J)
- **Git / GitHub**

---