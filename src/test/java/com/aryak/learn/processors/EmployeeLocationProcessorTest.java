package com.aryak.learn.processors;

import com.aryak.learn.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("EmployeeLocationProcessor Tests")
class EmployeeLocationProcessorTest {

    private EmployeeLocationProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new EmployeeLocationProcessor();
    }

    @Test
    @DisplayName("Should filter out employees from Glasgow")
    void shouldFilterOutEmployeesFromGlasgow() throws Exception {
        // Given
        Employee employee = new Employee(1L, "John Doe", "Glasgow", "john@example.com");

        // When
        Employee result = processor.process(employee);

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should pass through employees not from Glasgow")
    void shouldPassThroughEmployeesNotFromGlasgow() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Jane Smith", "London", "jane@example.com");

        // When
        Employee result = processor.process(employee);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEqualTo(employee);
        assertThat(result.getLocation()).isEqualTo("London");
    }

    @Test
    @DisplayName("Should handle employees from New York")
    void shouldHandleEmployeesFromNewYork() throws Exception {
        // Given
        Employee employee = new Employee(2L, "Bob Johnson", "New York", "bob@example.com");

        // When
        Employee result = processor.process(employee);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getName()).isEqualTo("Bob Johnson");
        assertThat(result.getLocation()).isEqualTo("New York");
    }

    @Test
    @DisplayName("Should be case sensitive for location matching")
    void shouldBeCaseSensitiveForLocationMatching() throws Exception {
        // Given
        Employee employee1 = new Employee(1L, "Test User", "glasgow", "test@example.com");
        Employee employee2 = new Employee(2L, "Test User", "GLASGOW", "test@example.com");

        // When
        Employee result1 = processor.process(employee1);
        Employee result2 = processor.process(employee2);

        // Then - Only exact "Glasgow" should be filtered
        assertThat(result1).isNotNull(); // lowercase passes through
        assertThat(result2).isNotNull(); // uppercase passes through
    }

    @Test
    @DisplayName("Should handle empty location")
    void shouldHandleEmptyLocation() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "", "test@example.com");

        // When
        Employee result = processor.process(employee);

        // Then
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("Should handle multiple employees in sequence")
    void shouldHandleMultipleEmployeesInSequence() throws Exception {
        // Given
        Employee emp1 = new Employee(1L, "John", "Glasgow", "john@test.com");
        Employee emp2 = new Employee(2L, "Jane", "London", "jane@test.com");
        Employee emp3 = new Employee(3L, "Bob", "Glasgow", "bob@test.com");
        Employee emp4 = new Employee(4L, "Alice", "Paris", "alice@test.com");

        // When & Then
        assertThat(processor.process(emp1)).isNull();
        assertThat(processor.process(emp2)).isNotNull();
        assertThat(processor.process(emp3)).isNull();
        assertThat(processor.process(emp4)).isNotNull();
    }
}
