# Learn Spring Batch

A comprehensive Spring Batch learning project demonstrating batch processing with multiple data sources, processors, and output destinations.

## Table of Contents

- [Overview](#overview)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Project Structure](#project-structure)
- [Quick Start](#quick-start)
- [Configuration](#configuration)
- [Batch Jobs](#batch-jobs)
- [Data Sources](#data-sources)
- [Data Outputs](#data-outputs)
- [Running the Application](#running-the-application)
- [Docker Services](#docker-services)
- [Monitoring](#monitoring)
- [Troubleshooting](#troubleshooting)

## Overview

This project demonstrates Spring Batch capabilities including:
- Multiple input formats (CSV, Excel, JSON, FTP, S3)
- Data transformation pipelines
- Multiple output destinations (RabbitMQ, Database, Files)
- Batch profiling and monitoring
- Integration with external services (FTP, RabbitMQ, SQL Server)

## Tech Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 25 | Programming Language |
| Spring Boot | 3.5.7 | Application Framework |
| Spring Batch | 5.2.4 | Batch Processing |
| Spring Integration | 6.5.3 | FTP Integration |
| Apache POI | 5.4.1 | Excel Processing |
| Spring Cloud AWS | 3.4.0 | S3 Integration |
| SQL Server | 2019 | Primary Database |
| RabbitMQ | 3.13 | Message Queue |
| H2 | Runtime | Embedded Database |
| Lombok | 1.18.42 | Code Generation |

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 25** - [Download JDK 25](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.9+** - Included via Maven Wrapper (`./mvnw`)
- **Docker & Docker Compose** - For running services ([Get Docker](https://docs.docker.com/get-docker/))
- **Git** - For version control

### Verify Installation

```bash
java -version    # Should show Java 25
./mvnw -version  # Should work without errors
docker --version # Should show Docker version
```

## Project Structure

```
learn-spring-batch/
├── src/main/java/com/aryak/learn/
│   ├── config/                    # Batch job configurations
│   │   ├── EmployeeJobConfig.java # Main employee batch job
│   │   ├── PersonConfig.java      # Person job configuration
│   │   ├── JobConfig.java         # Sample job configuration
│   │   ├── FtpConfig.java         # FTP integration setup
│   │   └── FtpJobLauncher.java    # Auto-trigger jobs from FTP
│   ├── model/                     # Data models
│   │   ├── Employee.java
│   │   ├── EmployeeProcessed.java
│   │   └── Person.java
│   ├── processors/                # Data transformation logic
│   │   ├── EmployeeLocationProcessor.java
│   │   ├── EmployeeEmailProcessor.java
│   │   └── PersonProcessor.java
│   ├── readers/                   # Custom readers
│   │   └── EmployeeReader.java
│   ├── writers/                   # Custom writers
│   │   ├── EmployeeWriter.java
│   │   └── RabbitMqWriter.java
│   ├── rowmappers/               # Excel row mappers
│   │   └── EmployeeRowMapper.java
│   └── utils/
│       └── S3Utils.java          # S3 helper utilities
├── src/main/resources/
│   ├── application.yml           # Application configuration
│   ├── docker-compose.yaml       # Infrastructure services
│   ├── employees.csv             # Sample CSV data
│   ├── employees.xlsx            # Sample Excel data
│   ├── employees.json            # Sample JSON data
│   └── ftp-data/                 # FTP test files
└── pom.xml                       # Maven dependencies

```

## Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/aryak0512/learn-spring-batch.git
cd learn-spring-batch
```

### 2. Start Infrastructure Services

Choose the profile based on your needs:

```bash
# Start SQL Server (recommended)
docker compose --profile sqlserver up -d

# Or start MySQL
docker compose --profile mysql up -d

# Start RabbitMQ (for messaging examples)
docker compose up rabbitmq -d

# Start FTP Server (for FTP integration examples)
docker compose up ftp-server -d
```

### 3. Build the Project

```bash
./mvnw clean install
```

### 4. Run the Application

```bash
./mvnw spring-boot:run
```

## Configuration

### Database Configuration

Edit `src/main/resources/application.yml`:

**SQL Server (Default):**
```yaml
spring:
  datasource:
    driver-class-name: com.microsoft.sqlserver.jdbc.SQLServerDriver
    url: jdbc:sqlserver://localhost:1433;databaseName=learn-batch;encrypt=true;trustServerCertificate=true
    username: sa
    password: YourStrong@Passw0rd
```

**MySQL:**
```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3307/learn-batch
    username: root
    password: example
```

### RabbitMQ Configuration

```yaml
rabbitmq:
  host: localhost
  port: 5672
  username: guest
  password: guest
```

### Batch Profiler

The project includes a custom batch profiler library. Enable/disable it:

```yaml
batch:
  profiler:
    enabled: false  # Set to true to enable profiling

management:
  endpoints:
    web:
      exposure:
        include: batch-profiler  # Access metrics at /actuator/batch-profiler
```

### FTP Configuration

Located in `FtpConfig.java` - automatically polls FTP server for new files and triggers batch jobs.

## Batch Jobs

### Employee Job

**Purpose:** Process employee data through transformation pipeline

**Flow:**
1. Read employee data (CSV/Excel/JSON/FTP/S3)
2. Process location standardization
3. Process email formatting
4. Write to RabbitMQ or Database

**Configuration:** `EmployeeJobConfig.java:64`

**Readers Available:**
- `employeeFlatFileItemReader` - CSV files
- `excelReader` - Excel (.xlsx) files
- `jsonItemReader` - JSON files
- `s3Reader` - AWS S3 files
- FTP auto-trigger via `FtpJobLauncher`

**Processors:**
- `EmployeeLocationProcessor` - Standardizes location data
- `EmployeeEmailProcessor` - Formats email addresses
- Composite processor chains both

**Writers:**
- `RabbitMqWriter` - Sends to RabbitMQ exchange
- `EmployeeWriter` - Database/file output

### Person Job

**Purpose:** Demonstration of multi-step batch processing

**Configuration:** `PersonConfig.java:98`

### First Job

**Purpose:** Simple tasklet-based job for learning basics

**Configuration:** `JobConfig.java:28`

## Data Sources

### CSV Files

Place CSV files in `src/main/resources/` or specify path via job parameter:

```bash
# Default: /Users/aryak/Downloads/learn-spring-batch/src/main/resources/employees.csv
# Custom path via job parameter: filePath
```

**Format:**
```csv
id,name,location,email
1,John Doe,NYC,john@example.com
```

### Excel Files

**Location:** `src/main/resources/employees.xlsx`

**Features:**
- Supports .xlsx format
- Skips header row
- Uses Apache POI

### JSON Files

**Location:** `src/main/resources/employees.json`

**Format:**
```json
[
  {
    "id": 1,
    "name": "John Doe",
    "location": "NYC",
    "email": "john@example.com"
  }
]
```

### FTP Server

**Auto-polling enabled** - drops files in FTP and jobs trigger automatically

**FTP Credentials:**
- Host: `localhost:21`
- Username: `demo`
- Password: `demo123`
- Upload directory: Maps to `./src/main/resources/ftp-data`

### AWS S3

Configure AWS credentials and uncomment S3 reader in `EmployeeJobConfig.java:154-168`

## Data Outputs

### RabbitMQ

**Exchange:** `employee_exchange`
**Routing Key:** `k1`

**Format:** JSON serialized `EmployeeProcessed` objects

**Access RabbitMQ Management UI:**
```
http://localhost:15672
Username: guest
Password: guest
```

### Database

Spring Batch metadata tables automatically created:
- `BATCH_JOB_INSTANCE`
- `BATCH_JOB_EXECUTION`
- `BATCH_STEP_EXECUTION`
- etc.

### CSV Output

Example in `EmployeeWriter.java` for file-based output

## Running the Application

### Option 1: IDE (IntelliJ IDEA / Eclipse)

1. Import as Maven project
2. Run `LearnSpringBatchApplication.java`

### Option 2: Command Line

```bash
./mvnw spring-boot:run
```

### Option 3: Executable JAR

```bash
./mvnw clean package
java -jar target/learn-spring-batch-0.0.1-SNAPSHOT.jar
```

### Running Jobs Manually

Jobs are configured with `spring.batch.job.enabled: false` to prevent auto-run.

To trigger jobs:

1. **Uncomment CommandLineRunner** in `LearnSpringBatchApplication.java:29`
2. **Configure job parameters:**

```java
JobParametersBuilder jobParamsBuilder = new JobParametersBuilder();
jobParamsBuilder.addJobParameter("tag", "xyz_dept", String.class);
jobParamsBuilder.addJobParameter("dept_id", 122, Integer.class);
jobParamsBuilder.addJobParameter("jobRun", LocalDateTime.now(), LocalDateTime.class);

jobLauncher.run(employeeJob, jobParamsBuilder.toJobParameters());
```

### FTP Triggered Jobs

1. Start FTP server: `docker compose up ftp-server -d`
2. Upload CSV file to FTP directory
3. Job automatically triggers on file detection

## Docker Services

### Start All Services

```bash
docker compose --profile sqlserver up -d
docker compose up rabbitmq ftp-server -d
```

### Service Details

| Service | Port | Credentials | Purpose |
|---------|------|-------------|---------|
| SQL Server | 1433 | sa / YourStrong@Passw0rd | Job repository |
| MySQL | 3307 | root / example | Alternative DB |
| RabbitMQ | 5672 | guest / guest | Message queue |
| RabbitMQ UI | 15672 | guest / guest | Management console |
| FTP Server | 21 | demo / demo123 | File source |

### Stop Services

```bash
docker compose down
docker compose --profile sqlserver down
```

### Clean Volumes

```bash
docker compose down -v
```

## Monitoring

### Spring Boot Actuator

Actuator endpoint exposed for batch profiler:

```bash
curl http://localhost:8011/actuator/batch-profiler
```

### RabbitMQ Management

Monitor queues and messages:
```
http://localhost:15672
```

### Database Monitoring

Query batch metadata:
```sql
SELECT * FROM BATCH_JOB_EXECUTION ORDER BY CREATE_TIME DESC;
SELECT * FROM BATCH_STEP_EXECUTION;
```

### Logs

Application logs show batch progress:
```yaml
logging:
  level:
    org.springframework.batch: DEBUG
    org.springframework.integration: DEBUG
```

## Troubleshooting

### Issue: Build fails with "Unknown host: maven.pkg.github.com"

**Solution:** The project uses a custom GitHub package. Ensure you have network access or authenticate:

```xml
<!-- In ~/.m2/settings.xml -->
<servers>
  <server>
    <id>github</id>
    <username>YOUR_GITHUB_USERNAME</username>
    <password>YOUR_GITHUB_TOKEN</password>
  </server>
</servers>
```

### Issue: SQL Server connection refused

**Solution:**
```bash
# Verify SQL Server is running
docker ps | grep sqlserver

# Check logs
docker logs <container-id>

# Restart SQL Server
docker compose --profile sqlserver restart
```

### Issue: RabbitMQ writer fails

**Solution:**
```bash
# Check RabbitMQ is running
docker ps | grep rabbitmq

# Create exchange manually via UI (http://localhost:15672)
# Exchange: employee_exchange
# Type: topic
```

### Issue: FTP files not triggering jobs

**Solution:**
```bash
# Check FTP logs
docker logs <ftp-container-id>

# Verify FTP directory mapping
ls -la src/main/resources/ftp-data

# Check FTP integration logs
# Set logging.level.org.springframework.integration.ftp: DEBUG
```

### Issue: Java version mismatch

**Solution:**
```bash
# Verify Java 25 is active
java -version

# Set JAVA_HOME if needed
export JAVA_HOME=/path/to/jdk-25
```

## Security

### Environment Variables

This project uses environment variables for sensitive configuration. Never commit credentials to version control!

**Setup:**
```bash
cp .env.example .env
# Edit .env with your actual credentials
```

**Required Variables:**
- `DB_PASSWORD` - Database password
- `RABBITMQ_PASSWORD` - RabbitMQ password
- `FTP_PASSWORD` - FTP server password

See `.env.example` for complete list.

### Security Features

- ✅ No hardcoded credentials
- ✅ Path traversal protection
- ✅ CSV injection prevention
- ✅ Input validation
- ✅ Secure actuator endpoints

**Security Documentation:**
- `SECURITY.md` - Detailed vulnerability report
- `SECURITY_FIXES_SUMMARY.md` - Summary of implemented fixes

### Security Best Practices

1. Always use environment variables for credentials
2. Never commit `.env` files
3. Validate all file paths before processing
4. Keep dependencies up to date
5. Enable security scanning in CI/CD

## Additional Resources

- [Spring Batch Documentation](https://docs.spring.io/spring-batch/reference/)
- [Spring Boot Reference](https://docs.spring.io/spring-boot/reference/)
- [Apache POI Guide](https://poi.apache.org/components/spreadsheet/)
- [RabbitMQ Tutorials](https://www.rabbitmq.com/tutorials)
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)

## Contributing

This is a learning project. Feel free to experiment and add new features!

## License

Educational/Learning Project

---

**Happy Batch Processing!** 🚀
