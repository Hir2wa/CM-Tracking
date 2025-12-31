# Car Management & Fuel Tracking System

A Java-based car management and fuel tracking application with a Spring Boot backend and CLI client.

---

## Why Spring Boot with Embedded Tomcat?

Spring Boot uses an **embedded Apache Tomcat server** - no separate installation needed!

- **Traditional Approach:** Install Tomcat → Deploy WAR file → Configure server
- **Spring Boot Approach:** Run `mvnw spring-boot:run` → Done!

Benefits:
- No external server setup required
- Project created via [Spring Initializr](https://start.spring.io)
- Everything packaged together for easy deployment

---

## Prerequisites

| Requirement | Version Used | Notes |
|-------------|--------------|-------|
| **Java JDK** | 17 | Tested with OpenJDK 17. Works with Java 17, 21, 23+ |
| **Maven** | 3.9.x | Included via `mvnw` wrapper (no install needed) |

### Changing Java Version

If you have a different Java version (21, 23, etc.), edit `BackEnd/pom.xml`:

```xml
<properties>
    <java.version>17</java.version>  <!-- Change to 21 or 23 if needed -->
</properties>
```

---

## Project Structure

```
tracking/
├── BackEnd/          # Spring Boot REST API + Servlet
│   └── src/main/java/car/management/tracking/
│       ├── controller/    # REST endpoints
│       ├── service/       # Business logic
│       ├── storage/       # In-memory database
│       ├── servlet/       # Manual servlet
│       └── model/         # Data models
└── Client/           # Java CLI Application
    └── src/
        ├── App.java       # Main entry point
        ├── dto/           # Data transfer objects
        └── service/       # HTTP client
```

---

## Requirements Implemented

### Part 1: Backend REST API
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/cars` | POST | Create a car (brand, model, year) |
| `/api/cars` | GET | List all cars |
| `/api/cars/{id}/fuel` | POST | Add fuel entry (liters, price, odometer) |
| `/api/cars/{id}/fuel/stats` | GET | Get fuel statistics |

### Part 2: Servlet Integration
| Endpoint | Description |
|----------|-------------|
| `/servlet/fuel-stats?carId={id}` | Manual HttpServlet with doGet |

- Extends `HttpServlet`, overrides `doGet`
- Manually parses `carId` from query parameters
- Sets `Content-Type: application/json` explicitly
- Uses same Service layer as REST API

### Part 3: CLI Application
| Command | Description |
|---------|-------------|
| `create-car --brand <> --model <> --year <>` | Register a car |
| `add-fuel --carId <> --liters <> --price <> --odometer <>` | Add fuel entry |
| `fuel-stats --carId <>` | View fuel statistics |
| `list-cars` | List all cars |

---

## How to Run

### Step 1: Start Backend Server

```bash
cd BackEnd
```

**Clean and Build:**
```bash
.\mvnw.cmd clean install
```

**Run the Server:**
```bash
.\mvnw.cmd spring-boot:run
```

Server starts on: `http://localhost:9090`

**Alternative - Run main class directly:**
```bash
.\mvnw.cmd clean compile exec:java -Dexec.mainClass=car.management.tracking.TrackingApplication
```

### Step 2: Compile Client (One Time)

Open a **new terminal** and run:

```bash
cd Client
javac -d out src\App.java src\dto\*.java src\service\*.java
```

### Step 3: Run CLI Commands

**Create a car:**
```bash
java -cp out App create-car --brand Toyota --model Corolla --year 2020
```

**List all cars:**
```bash
java -cp out App list-cars
```

**Add fuel entries:**
```bash
java -cp out App add-fuel --carId 1 --liters 40 --price 3000 --odometer 45000
java -cp out App add-fuel --carId 1 --liters 35 --price 2500 --odometer 45500
```

**View fuel statistics:**
```bash
java -cp out App fuel-stats --carId 1
```

**Expected Output:**
```
Total fuel: 75.0 L
Total cost: 5500.0
Average consumption: 15.0 L/100km
```

### Step 4: Interactive Menu (Alternative)

```bash
java -cp out App
```

```
====================================================
       Car Management & Fuel Tracking System
====================================================
  1 -> Create Car
  2 -> Add Fuel
  3 -> View Fuel Stats (REST API)
  4 -> View Fuel History
  5 -> List All Cars
  6 -> View Fuel Stats (Servlet)
  0 -> Exit
====================================================
```

---

## Maven Commands Reference

| Command | Description |
|---------|-------------|
| `.\mvnw.cmd clean` | Remove target folder |
| `.\mvnw.cmd compile` | Compile source code |
| `.\mvnw.cmd test` | Run tests |
| `.\mvnw.cmd install` | Build and install to local repo |
| `.\mvnw.cmd spring-boot:run` | Run the application |
| `.\mvnw.cmd clean install` | Clean + full build |

---

## Technologies Used

- **Backend:** Spring Boot 3.5.9, Jakarta Servlet API
- **Client:** Java 17, java.net.http.HttpClient
- **Storage:** In-memory (List/Map)
- **Build:** Maven 3.9.x (via wrapper)

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| Port 9090 in use | Change port in `BackEnd/src/main/resources/application.properties` |
| Java version mismatch | Update `<java.version>` in `pom.xml` |
| Client can't connect | Ensure backend is running first |

---

## Author

Car Management & Fuel Tracking System - Technical Assignment
