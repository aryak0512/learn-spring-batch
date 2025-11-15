# Security Vulnerability Report

**Project:** learn-spring-batch
**Scan Date:** 2025-11-15
**Status:** 🔴 CRITICAL ISSUES FOUND

## Executive Summary

This security audit identified **7 critical** and **3 medium** severity vulnerabilities that require immediate attention.

---

## Critical Vulnerabilities

### 1. Hardcoded Database Credentials
**Severity:** 🔴 CRITICAL
**CWE:** CWE-798 (Use of Hard-coded Credentials)

**Affected Files:**
- `src/main/resources/application.yml` (lines 8, 36)
- `src/main/resources/docker-compose.yaml` (lines 13, 28)
- `README.md` (documentation)

**Details:**
```yaml
# application.yml
password: YourStrong@Passw0rd  # Hardcoded SQL Server password
password: guest                # Hardcoded RabbitMQ password
```

**Impact:**
- Credentials exposed in version control
- Easy access for attackers who gain repository access
- Violation of security best practices

**Remediation:**
- Use environment variables for all credentials
- Implement Spring Boot's externalized configuration
- Add sensitive files to `.gitignore`
- Use secret management tools (Vault, AWS Secrets Manager)

---

### 2. Hardcoded FTP Credentials
**Severity:** 🔴 CRITICAL
**CWE:** CWE-798

**Affected Files:**
- `src/main/java/com/aryak/learn/config/FtpConfig.java` (line 33)

**Details:**
```java
factory.setUsername("demo");
factory.setPassword("demo123");  // Hardcoded in source code
```

**Impact:**
- FTP credentials hardcoded in Java source code
- Exposed in compiled bytecode
- Cannot be changed without recompilation

**Remediation:**
- Move credentials to `application.yml` with property injection
- Use Spring's `@Value` annotation
- Externalize via environment variables

---

### 3. Absolute Path Hardcoding
**Severity:** 🔴 CRITICAL
**CWE:** CWE-426 (Untrusted Search Path)

**Affected Files:**
- `src/main/java/com/aryak/learn/readers/EmployeeReader.java` (line 20)
- `src/main/java/com/aryak/learn/config/EmployeeJobConfig.java` (lines 100, 130, 150)

**Details:**
```java
// Hardcoded absolute paths - not portable
Path.of("/Users/aryak/Downloads/learn-spring-batch/src/main/resources/employees.csv")
new FileSystemResource("/Users/aryak/Downloads/learn-spring-batch/src/main/resources/employees.xlsx")
```

**Impact:**
- Application breaks on different systems
- Exposes internal directory structure
- Makes deployment difficult

**Remediation:**
- Use classpath resources: `classpath:employees.csv`
- Use Spring's `ResourceLoader`
- Make paths configurable via properties

---

### 4. Path Traversal Vulnerability
**Severity:** 🔴 CRITICAL
**CWE:** CWE-22 (Path Traversal)

**Affected Files:**
- `src/main/java/com/aryak/learn/config/EmployeeJobConfig.java` (line 102)
- `src/main/java/com/aryak/learn/config/FtpJobLauncher.java` (line 36)

**Details:**
```java
// No validation on filePath parameter
reader.setResource(new FileSystemResource(filePath == null ? defaultPath : filePath));

// FTP file path not validated
jobParamsBuilder.addJobParameter("filePath", file.getAbsolutePath(), String.class);
```

**Impact:**
- Attacker can use `../../etc/passwd` to read sensitive files
- Unrestricted file system access
- Data exfiltration risk

**Remediation:**
```java
// Add path validation
private void validateFilePath(String filePath) {
    Path path = Paths.get(filePath).normalize();
    if (path.startsWith("..") || path.isAbsolute()) {
        throw new SecurityException("Invalid file path");
    }
}
```

---

### 5. CSV Injection Risk
**Severity:** 🔴 CRITICAL
**CWE:** CWE-1236 (CSV Injection)

**Affected Files:**
- `src/main/java/com/aryak/learn/readers/EmployeeReader.java` (line 28)
- All CSV processing code

**Details:**
```java
// No validation on CSV content
String[] columnValues = lines.get(count++).split(",");
// Direct parsing without sanitization
```

**Impact:**
- Malicious formulas in CSV can execute code when opened in Excel
- Examples: `=cmd|'/c calc'!A1`, `=HYPERLINK("http://evil.com")`
- Can lead to remote code execution

**Remediation:**
- Sanitize CSV values that start with: `=`, `+`, `-`, `@`
- Use proper CSV parsing libraries with security features
- Validate input data against expected patterns

---

### 6. Missing Input Validation
**Severity:** 🔴 CRITICAL
**CWE:** CWE-20 (Improper Input Validation)

**Affected Files:**
- `src/main/java/com/aryak/learn/readers/EmployeeReader.java` (lines 29-32)
- All data processors

**Details:**
```java
// No array bounds checking
long id = Long.parseLong(columnValues[0]);  // Can throw ArrayIndexOutOfBoundsException
// No data format validation
// No email validation
```

**Impact:**
- Application crashes from malformed data
- NumberFormatException not handled
- Invalid data processed without validation

**Remediation:**
```java
if (columnValues.length < 4) {
    throw new IllegalArgumentException("Invalid CSV format");
}
// Add try-catch for parsing
// Validate email format
// Validate data types
```

---

### 7. Unsecured Actuator Endpoints
**Severity:** 🟡 MEDIUM
**CWE:** CWE-284 (Improper Access Control)

**Affected Files:**
- `src/main/resources/application.yml` (lines 38-42)

**Details:**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: batch-profiler  # Exposed without authentication
```

**Impact:**
- Sensitive batch metrics exposed publicly
- No authentication required
- Information disclosure

**Remediation:**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info  # Only expose necessary endpoints
  endpoint:
    health:
      show-details: when-authorized
spring:
  security:
    user:
      name: admin
      password: ${ACTUATOR_PASSWORD}
```

---

## Medium Severity Issues

### 8. Insufficient Exception Handling
**Severity:** 🟡 MEDIUM
**CWE:** CWE-755

**Affected Files:**
- `src/main/java/com/aryak/learn/writers/RabbitMqWriter.java` (line 40)

**Details:**
```java
// Generic exception handling loses context
throw new RuntimeException("Rabbit MQ exception");
```

**Remediation:**
- Preserve original exception
- Add proper error logging
- Implement retry mechanisms

---

### 9. S3 Configuration Exposure
**Severity:** 🟡 MEDIUM
**CWE:** CWE-200

**Affected Files:**
- `src/main/java/com/aryak/learn/config/EmployeeJobConfig.java` (line 157)

**Details:**
```java
// Bucket and file names hardcoded
s3Utils.getResponseStream("<your-bucket>", "<your-filename>");
```

**Remediation:**
- Move to configuration properties
- Implement IAM roles instead of access keys
- Use AWS Secrets Manager

---

### 10. Batch Job Auto-execution Risk
**Severity:** 🟡 MEDIUM
**CWE:** CWE-749

**Affected Files:**
- `src/main/resources/application.yml` (line 17)

**Details:**
```yaml
batch:
  job:
    enabled: false  # Good! But commented code exists in main class
```

**Impact:**
- Accidentally enabling auto-run could process production data
- FTP poller automatically triggers jobs

**Remediation:**
- Keep disabled in production
- Add explicit confirmation for job execution
- Implement job execution approval workflow

---

## Dependency Vulnerabilities

**Status:** ⚠️ NOT SCANNED

**Recommendation:**
Add OWASP Dependency Check to Maven:

```xml
<plugin>
    <groupId>org.owasp</groupId>
    <artifactId>dependency-check-maven</artifactId>
    <version>10.0.4</version>
    <executions>
        <execution>
            <goals>
                <goal>check</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

---

## Remediation Priority

### Immediate (Critical)
1. ✅ Remove hardcoded credentials - Replace with environment variables
2. ✅ Fix path traversal vulnerability - Add path validation
3. ✅ Replace absolute paths - Use classpath resources

### Short Term (1-2 weeks)
4. ✅ Add input validation - Validate all user inputs
5. ✅ Secure actuator endpoints - Add authentication
6. ✅ Fix CSV injection - Sanitize CSV content

### Medium Term (1 month)
7. ✅ Add dependency scanning - Integrate OWASP Dependency Check
8. ✅ Implement secret management - Use Vault or cloud secrets
9. ✅ Add security testing - Integrate security scans in CI/CD

---

## Security Best Practices

### 1. Environment Variables
```bash
# .env file (add to .gitignore)
DB_PASSWORD=secure_password_here
RABBITMQ_PASSWORD=secure_password_here
FTP_PASSWORD=secure_password_here
```

### 2. Spring Security Configuration
```yaml
spring:
  security:
    user:
      name: ${SECURITY_USER:admin}
      password: ${SECURITY_PASSWORD:changeme}
```

### 3. File Path Validation
```java
public class FilePathValidator {
    private static final Path BASE_DIR = Paths.get("data");

    public static Path validatePath(String userPath) {
        Path normalized = BASE_DIR.resolve(userPath).normalize();
        if (!normalized.startsWith(BASE_DIR)) {
            throw new SecurityException("Path traversal attempt detected");
        }
        return normalized;
    }
}
```

---

## Compliance Checklist

- [ ] OWASP Top 10 compliance
- [ ] CWE Top 25 compliance
- [ ] SOC 2 security controls
- [ ] GDPR data protection (if applicable)
- [ ] Secret scanning in CI/CD
- [ ] Regular dependency updates
- [ ] Security code reviews
- [ ] Penetration testing

---

## Additional Resources

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [CWE Database](https://cwe.mitre.org/)
- [Spring Boot Security Best Practices](https://docs.spring.io/spring-boot/reference/web/spring-security.html)

---

**Next Steps:** Review and implement fixes in order of priority. Re-scan after fixes are applied.
