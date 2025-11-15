package com.aryak.learn.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("EmployeeProcessed Model Tests")
class EmployeeProcessedTest {

    @Test
    @DisplayName("Should create EmployeeProcessed with setters")
    void shouldCreateEmployeeProcessedWithSetters() {
        // Given
        EmployeeProcessed employee = new EmployeeProcessed();

        // When
        employee.setId(1L);
        employee.setName("John Doe");
        employee.setLocation("New York");
        employee.setEmail("john@yahoo.com");

        // Then
        assertThat(employee).isNotNull();
        assertThat(employee.getId()).isEqualTo(1L);
        assertThat(employee.getName()).isEqualTo("John Doe");
        assertThat(employee.getLocation()).isEqualTo("New York");
        assertThat(employee.getEmail()).isEqualTo("john@yahoo.com");
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCode() {
        // Given
        EmployeeProcessed emp1 = new EmployeeProcessed();
        emp1.setId(1L);
        emp1.setName("John");
        emp1.setLocation("NYC");
        emp1.setEmail("john@test.com");

        EmployeeProcessed emp2 = new EmployeeProcessed();
        emp2.setId(1L);
        emp2.setName("John");
        emp2.setLocation("NYC");
        emp2.setEmail("john@test.com");

        EmployeeProcessed emp3 = new EmployeeProcessed();
        emp3.setId(2L);
        emp3.setName("Jane");

        // Then
        assertThat(emp1).isEqualTo(emp2);
        assertThat(emp1).isNotEqualTo(emp3);
        assertThat(emp1.hashCode()).isEqualTo(emp2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString correctly")
    void shouldGenerateToString() {
        // Given
        EmployeeProcessed employee = new EmployeeProcessed();
        employee.setId(1L);
        employee.setName("John Doe");
        employee.setLocation("NYC");
        employee.setEmail("john@yahoo.com");

        // When
        String toString = employee.toString();

        // Then
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("name=John Doe");
        assertThat(toString).contains("location=NYC");
        assertThat(toString).contains("email=john@yahoo.com");
    }
}
