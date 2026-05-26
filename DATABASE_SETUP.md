# Live Auction - Database Configuration Guide

## Quick Start (H2 - In-Memory Database)
**Default Configuration - No Setup Required**

```bash
cd live-auction
.\mvnw.cmd spring-boot:run
```

- **URL:** http://localhost:8080
- **H2 Console:** http://localhost:8080/h2-console
- **JDBC URL:** jdbc:h2:mem:live_auction
- **Username:** sa
- **Password:** (empty)

---

## MySQL Setup Guide

### Prerequisites
- MySQL 8.0+ installed and running
- MySQL root access

### Step 1: Create Database and User

**Option A: Using Command Line**
```bash
cd live-auction
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql" -u root -p < setup.sql
```

**Option B: Manual SQL Execution**
```sql
-- Open MySQL client and run:
CREATE DATABASE IF NOT EXISTS live_auction;
CREATE USER 'auction'@'localhost' IDENTIFIED BY 'auction_pass';
GRANT ALL PRIVILEGES ON live_auction.* TO 'auction'@'localhost';
FLUSH PRIVILEGES;
```

### Step 2: Run Application with MySQL Profile

```bash
cd live-auction
.\mvnw.cmd clean package -DskipTests -q
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql"
```

Or with the JAR:
```bash
java -jar target/live-auction-1.0.0.jar --spring.profiles.active=mysql
```

- **URL:** http://localhost:8080
- **Database URL:** jdbc:mysql://localhost:3306/live_auction
- **Username:** auction
- **Password:** auction_pass

---

## Configuration Files

| File | Purpose |
|------|---------|
| `application.properties` | Default H2 (development) |
| `application-mysql.properties` | MySQL configuration |
| `setup.sql` | MySQL initialization script |

---

## Switching Between Databases

### To Use H2 (Default):
```bash
.\mvnw.cmd spring-boot:run
```

### To Use MySQL:
```bash
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql"
```

---

## Troubleshooting

**MySQL Connection Errors:**
- Verify MySQL service is running: `Get-Service MySQL80`
- Check credentials in `application-mysql.properties`
- Ensure database exists: `mysql -u auction -p -e "SELECT * FROM information_schema.databases;"`

**Port Already in Use:**
```bash
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

---

## Features

### Real-Time Bidding with WebSocket
- Live bid synchronization across all clients
- STOMP protocol with SockJS fallback
- Concurrent bid handling

### Database Options
- **H2:** Perfect for development and testing
- **MySQL:** Production-ready relational database

---

## Technology Stack

- **Framework:** Spring Boot 3.2.0
- **WebSocket:** STOMP + SockJS
- **Database:** H2 or MySQL 8.0
- **JPA:** Hibernate ORM
- **Frontend:** HTML5, CSS3, JavaScript (SockJS/STOMP)

