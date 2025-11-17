package com.aryak.learn.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Employee Model Tests")
class EmployeeTest {

    @Test
    @DisplayName("Should create employee with all args constructor")
    void shouldCreateEmployeeWithAllArgsConstructor() {
        // Given
        Long id = 1L;
        String name = "John Doe";
        String location = "New York";
        String email = "john@example.com";

        // When
        Employee employee = new Employee(id, name, location, email);

        // Then
        assertThat(employee).isNotNull();
        assertThat(employee.getId()).isEqualTo(id);
        assertThat(employee.getName()).isEqualTo(name);
        assertThat(employee.getLocation()).isEqualTo(location);
        assertThat(employee.getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("Should create employee with no args constructor")
    void shouldCreateEmployeeWithNoArgsConstructor() {
        // When
        Employee employee = new Employee();

        // Then
        assertThat(employee).isNotNull();
        assertThat(employee.getId()).isNull();
        assertThat(employee.getName()).isNull();
        assertThat(employee.getLocation()).isNull();
        assertThat(employee.getEmail()).isNull();
    }

    @Test
    @DisplayName("Should set and get employee properties")
    void shouldSetAndGetProperties() {
        // Given
        Employee employee = new Employee();

        // When
        employee.setId(100L);
        employee.setName("Jane Smith");
        employee.setLocation("London");
        employee.setEmail("jane@example.com");

        // Then
        assertThat(employee.getId()).isEqualTo(100L);
        assertThat(employee.getName()).isEqualTo("Jane Smith");
        assertThat(employee.getLocation()).isEqualTo("London");
        assertThat(employee.getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    @DisplayName("Should implement equals and hashCode correctly")
    void shouldImplementEqualsAndHashCode() {
        // Given
        Employee employee1 = new Employee(1L, "John", "NYC", "john@test.com");
        Employee employee2 = new Employee(1L, "John", "NYC", "john@test.com");
        Employee employee3 = new Employee(2L, "Jane", "LA", "jane@test.com");

        // Then
        assertThat(employee1).isEqualTo(employee2);
        assertThat(employee1).isNotEqualTo(employee3);
        assertThat(employee1.hashCode()).isEqualTo(employee2.hashCode());
    }

    @Test
    @DisplayName("Should generate toString correctly")
    void shouldGenerateToString() {
        // Given
        Employee employee = new Employee(1L, "John Doe", "NYC", "john@example.com");

        // When
        String toString = employee.toString();

        // Then
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("name=John Doe");
        assertThat(toString).contains("location=NYC");
        assertThat(toString).contains("email=john@example.com");
    }

    @Test
    @DisplayName("Should handle null values")
    void shouldHandleNullValues() {
        // Given & When
        Employee employee = new Employee(null, null, null, null);

        // Then
        assertThat(employee.getId()).isNull();
        assertThat(employee.getName()).isNull();
        assertThat(employee.getLocation()).isNull();
        assertThat(employee.getEmail()).isNull();
    }
}
