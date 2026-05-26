# Live Auction Application - Database Configuration

## Current Status ✅

**Default Profile (H2 In-Memory Database)**
- Application is **running** at `http://localhost:8080`
- No external database required
- Perfect for development and testing
- Data persists in memory during session

---

## Database Configuration Options

### 1. **H2 (Default - Currently Running)**

**Use this when:**
- Local development
- Testing
- No external database available

**Configuration File:**
```
src/main/resources/application.properties
```

**Features:**
- ✅ Zero setup required
- ✅ Embedded in-memory database
- ✅ H2 Console available at `/h2-console`
- ⚠️ Data lost on application restart

**Connection Details:**
- JDBC URL: `jdbc:h2:mem:live_auction`
- Username: `sa`
- Password: (empty)
- H2 Console: http://localhost:8080/h2-console

---

### 2. **MySQL 8.0 (Production-Ready)**

**Use this when:**
- Production deployment
- Persistent data storage required
- Team collaboration needed

**Configuration File:**
```
src/main/resources/application-mysql.properties
```

#### MySQL Setup Instructions

**Step 1: Create Database and User**

Run the provided setup script:
```bash
cd c:\Users\Administrator\Desktop\live-auction

# Connect to MySQL with root
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql" -u root -p
```

Then execute in MySQL prompt:
```sql
CREATE DATABASE IF NOT EXISTS live_auction;
CREATE USER 'auction'@'localhost' IDENTIFIED BY 'auction_pass';
GRANT ALL PRIVILEGES ON live_auction.* TO 'auction'@'localhost';
FLUSH PRIVILEGES;
```

Or run the batch setup file:
```bash
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql" -u root -p < setup.sql
```

**Step 2: Start Application with MySQL Profile**

```bash
cd c:\Users\Administrator\Desktop\live-auction
.\mvnw.cmd clean package -DskipTests -q
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql"
```

Or using the compiled JAR:
```bash
java -jar target/live-auction-1.0.0.jar --spring.profiles.active=mysql
```

**Step 3: Access Application**
- URL: http://localhost:8080
- Database: MySQL `live_auction`

**MySQL User Credentials:**
- Username: `auction`
- Password: `auction_pass`
- Host: `localhost`

---

### 3. **MySQL with Root User (Alternative)**

**Configuration File:**
```
src/main/resources/application-mysql-root.properties
```

**Start Command:**
```bash
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql-root"
```

⚠️ **Note:** Ensure MySQL root user has no password or update the configuration accordingly.

---

## Quick Reference: Starting the Application

### H2 (Default)
```bash
cd c:\Users\Administrator\Desktop\live-auction
.\mvnw.cmd spring-boot:run
```

### MySQL
```bash
cd c:\Users\Administrator\Desktop\live-auction
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql"
```

### MySQL Root
```bash
cd c:\Users\Administrator\Desktop\live-auction
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql-root"
```

---

## Configuration Files Layout

```
live-auction/
├── src/main/resources/
│   ├── application.properties          # H2 Configuration (Default)
│   ├── application-mysql.properties    # MySQL Configuration
│   └── application-mysql-root.properties # MySQL Root Config
├── setup.sql                           # MySQL Database Setup Script
├── DATABASE_SETUP.md                   # Detailed Setup Guide
└── README.md                           # Project Overview
```

---

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | Spring Boot | 3.2.0 |
| Database | H2 or MySQL 8.0 | - |
| ORM | Hibernate (Spring Data JPA) | - |
| WebSocket | STOMP + SockJS | - |
| Build Tool | Maven | 3.9.6 |
| Java | JDK | 17+ |

---

## Features

✅ **Real-Time Bidding**
- Live WebSocket communication
- STOMP protocol with automatic SockJS fallback
- Concurrent bid handling with synchronized database

✅ **Database Flexibility**
- Quick start with H2 (no setup)
- Scale to MySQL for production
- Automatic schema creation and updates

✅ **Web Interface**
- Responsive HTML5/CSS3 design
- Real-time auction updates
- Live bid notifications

---

## Troubleshooting

### Port 8080 Already in Use
```bash
netstat -ano | findstr :8080
# Then kill the process
taskkill /PID <PID> /F
```

### MySQL Connection Failed
- Verify MySQL service: `Get-Service MySQL80`
- Check credentials in `application-mysql.properties`
- Verify database created: `mysql -u auction -p -e "USE live_auction; SHOW TABLES;"`

### H2 Console Not Accessible
- Ensure running on default profile
- Visit: http://localhost:8080/h2-console
- Use credentials: sa / (empty password)

### Clean Build Required
```bash
.\mvnw.cmd clean package -DskipTests -q
```

---

## Files Modified/Created

| File | Purpose |
|------|---------|
| `mvnw.cmd` | Fixed Maven wrapper configuration |
| `pom.xml` | Added H2 dependency |
| `application.properties` | H2 default configuration |
| `application-mysql.properties` | MySQL configuration |
| `application-mysql-root.properties` | MySQL root user alternative |
| `setup.sql` | Database initialization script |
| `DATABASE_SETUP.md` | Detailed setup instructions |
| `CONFIG_GUIDE.md` | This file - configuration reference |

---

## Next Steps

1. **For Development:** Continue using H2 (already running)
2. **For MySQL Setup:** Follow the MySQL Setup Instructions above
3. **For Production:** Use MySQL with proper backups and monitoring

---

## Resources

- Spring Boot: https://spring.io/projects/spring-boot
- Spring WebSocket: https://spring.io/guides/gs/messaging-stomp-websocket/
- MySQL Official: https://dev.mysql.com/
- H2 Database: https://www.h2database.com/

