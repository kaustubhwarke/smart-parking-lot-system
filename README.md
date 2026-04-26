# Smart Parking Lot System

## 📋 Project Brief

A **Spring Boot** backend application for managing a smart parking lot with vehicle entry/exit, spot allocation, and fee calculation.

---

## 🎯 Objective

Design the low-level architecture for a backend system of a **smart parking lot**. This system should handle:

- Vehicle entry and exit management
- Parking space allocation
- Fee calculation

---

## 🚧 Problem Statement

Imagine a parking lot in an urban area with **multiple floors** and **numerous parking spots**. The goal is to create a low-level design for a system that:

- Automatically assigns parking spots based on vehicle size and availability
- Tracks the time each vehicle spends in the parking lot
- Calculates parking fees upon exit

---

## ✅ Functional Requirements

### 1. Parking Spot Allocation
Automatically assign an available parking spot to a vehicle when it enters, based on the vehicle's size (e.g., **motorcycle**, **car**, **bus**).

### 2. Check-In and Check-Out
Record the **entry** and **exit** times of vehicles.

### 3. Parking Fee Calculation
Calculate fees based on the **duration of stay** and **vehicle type**.

### 4. Real-Time Availability Update
Update the availability of parking spots **in real-time** as vehicles enter and leave.

---

## 🏗️ Design Aspects to Consider

| Aspect | Description |
|---|---|
| **Data Model** | Design a database schema to manage parking spots, vehicles, and parking transactions. |
| **Spot Allocation Algorithm** | Develop an algorithm to efficiently assign parking spots to incoming vehicles. |
| **Fee Calculation Logic** | Implement logic to calculate fees based on parking duration and vehicle type. |
| **Concurrency Handling** | Ensure the system can handle multiple vehicles entering or exiting simultaneously. |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2.5 |
| **REST API** | Spring Web (Spring MVC) |
| **Persistence** | Spring Data JPA + Hibernate |
| **Database** | H2 (In-Memory, for dev/test) |
| **Validation** | Spring Boot Validation (Jakarta) |
| **Build Tool** | Apache Maven 3.x |
| **Utilities** | Lombok |

---

## 📁 Project Structure

```
smart-parking-lot-system/
├── src/
│   ├── main/
│   │   ├── java/com/smartparking/
│   │   │   └── SmartParkingLotSystemApplication.java   # Main entry point
│   │   └── resources/
│   │       └── application.properties                  # App configuration
│   └── test/
│       └── java/com/smartparking/
│           └── SmartParkingLotSystemApplicationTests.java
├── pom.xml                                             # Maven dependencies
├── .gitignore
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+
- Git

### Clone the Repository

```bash
git clone https://github.com/<your-username>/smart-parking-lot-system.git
cd smart-parking-lot-system
```

### Build the Project

```bash
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

The application will start at: **http://localhost:8080**

### Access H2 Console (In-Memory DB)

Open your browser and go to: **http://localhost:8080/h2-console**

| Field | Value |
|---|---|
| JDBC URL | `jdbc:h2:mem:parkingdb` |
| Username | `sa` |
| Password | _(leave blank)_ |

---

## 🧪 Run Tests

```bash
mvn test
```

---

## 📌 How to Set Up Spring Boot in an Existing Git Repo

> If you already have a cloned repo and want to add a Spring Boot project:

1. **Go to [start.spring.io](https://start.spring.io/)** and configure your project.
2. **Generate & download** the zip.
3. **Extract** the contents into your cloned repo folder (merge, don't replace README/`.git`).
4. **Commit** the new files:
   ```bash
   git add .
   git commit -m "feat: initialize Spring Boot project structure"
   git push origin main
   ```

---

## 👤 Author

**Kaustubh Warke**
