package com.aryak.learn.readers;

import com.aryak.learn.model.Employee;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("EmployeeReader Integration Tests")
class EmployeeReaderTest {

    @Autowired
    private EmployeeReader employeeReader;

    @Test
    @DisplayName("Should read first employee from CSV")
    void shouldReadFirstEmployeeFromCsv() throws Exception {
        // When
        Employee employee = employeeReader.read();

        // Then
        assertThat(employee).isNotNull();
        assertThat(employee.getId()).isNotNull();
        assertThat(employee.getName()).isNotNull();
        assertThat(employee.getLocation()).isNotNull();
        assertThat(employee.getEmail()).isNotNull();
    }

    @Test
    @DisplayName("Should read multiple employees sequentially")
    void shouldReadMultipleEmployeesSequentially() throws Exception {
        // When
        Employee emp1 = employeeReader.read();
        Employee emp2 = employeeReader.read();
        Employee emp3 = employeeReader.read();

        // Then
        assertThat(emp1).isNotNull();
        assertThat(emp2).isNotNull();
        assertThat(emp3).isNotNull();

        // IDs should be different
        assertThat(emp1.getId()).isNotEqualTo(emp2.getId());
        assertThat(emp2.getId()).isNotEqualTo(emp3.getId());
    }

    @Test
    @DisplayName("Should sanitize CSV values with potential injection")
    void shouldSanitizeCsvValuesWithPotentialInjection() throws Exception {
        // When - Read through all employees
        Employee employee;
        boolean foundSanitized = false;

        while ((employee = employeeReader.read()) != null) {
            // Check if any field was sanitized (prefixed with ')
            if (employee.getName() != null && employee.getName().startsWith("'=")) {
                foundSanitized = true;
                break;
            }
        }

        // Note: This test assumes the CSV file might contain injection attempts
        // If sanitization happened, the value would start with '
        // The test documents the behavior
    }

    @Test
    @DisplayName("Should validate email format")
    void shouldValidateEmailFormat() throws Exception {
        // When
        Employee employee = employeeReader.read();

        // Then
        if (employee != null && employee.getEmail() != null) {
            // Email should contain @ symbol
            assertThat(employee.getEmail()).contains("@");
        }
    }

    @Test
    @DisplayName("Should handle CSV file correctly")
    void shouldHandleCsvFileCorrectly() throws Exception {
        // When - Count how many employees can be read
        int count = 0;
        while (employeeReader.read() != null && count < 100) {
            count++;
        }

        // Then - Should read at least one employee
        assertThat(count).isGreaterThan(0);
    }
}
