package com.aryak.learn.processors;

import com.aryak.learn.model.Employee;
import com.aryak.learn.model.EmployeeProcessed;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("EmployeeEmailProcessor Tests")
class EmployeeEmailProcessorTest {

    private EmployeeEmailProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new EmployeeEmailProcessor();
    }

    @Test
    @DisplayName("Should transform gmail to yahoo and lowercase")
    void shouldTransformGmailToYahooAndLowercase() throws Exception {
        // Given
        Employee employee = new Employee(1L, "John Doe", "New York", "John@Gmail.com");

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("john@yahoo.com");
    }

    @Test
    @DisplayName("Should copy all employee properties")
    void shouldCopyAllEmployeeProperties() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Jane Smith", "London", "jane@gmail.com");

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Jane Smith");
        assertThat(result.getLocation()).isEqualTo("London");
        assertThat(result.getEmail()).isEqualTo("jane@yahoo.com");
    }

    @Test
    @DisplayName("Should handle uppercase email")
    void shouldHandleUppercaseEmail() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "NYC", "TEST@GMAIL.COM");

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result.getEmail()).isEqualTo("test@yahoo.com");
    }

    @Test
    @DisplayName("Should handle mixed case email")
    void shouldHandleMixedCaseEmail() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "NYC", "TeSt@GmAiL.CoM");

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result.getEmail()).isEqualTo("test@yahoo.com");
    }

    @ParameterizedTest
    @CsvSource({
        "'user@gmail.com', 'user@yahoo.com'",
        "'admin@Gmail.com', 'admin@yahoo.com'",
        "'test@GMAIL.COM', 'test@yahoo.com'",
        "'contact@gmail.co.uk', 'contact@yahoo.co.uk'",
        "'user@yahoo.com', 'user@yahoo.com'",
        "'user@outlook.com', 'user@outlook.com'"
    })
    @DisplayName("Should transform emails correctly - parameterized")
    void shouldTransformEmailsCorrectly(String input, String expected) throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "NYC", input);

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result.getEmail()).isEqualTo(expected);
    }

    @Test
    @DisplayName("Should not transform non-gmail domains")
    void shouldNotTransformNonGmailDomains() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "NYC", "user@outlook.com");

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result.getEmail()).isEqualTo("user@outlook.com");
    }

    @Test
    @DisplayName("Should handle email with multiple gmail occurrences")
    void shouldHandleEmailWithMultipleGmailOccurrences() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "NYC", "gmail@gmail.com");

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result.getEmail()).isEqualTo("yahoo@yahoo.com");
    }

    @Test
    @DisplayName("Should preserve original employee object")
    void shouldPreserveOriginalEmployeeObject() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "NYC", "test@gmail.com");
        String originalEmail = employee.getEmail();

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(employee.getEmail()).isEqualTo(originalEmail); // Original unchanged
        assertThat(result.getEmail()).isEqualTo("test@yahoo.com"); // Transformed
    }

    @Test
    @DisplayName("Should handle empty email")
    void shouldHandleEmptyEmail() throws Exception {
        // Given
        Employee employee = new Employee(1L, "Test User", "NYC", "");

        // When
        EmployeeProcessed result = processor.process(employee);

        // Then
        assertThat(result.getEmail()).isEmpty();
    }
}
