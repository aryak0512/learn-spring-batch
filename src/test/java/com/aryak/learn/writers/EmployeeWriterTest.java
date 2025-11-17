package com.aryak.learn.writers;

import com.aryak.learn.model.EmployeeProcessed;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.batch.item.Chunk;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeWriter Tests")
class EmployeeWriterTest {

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private ObjectWriter objectWriter;

    private EmployeeWriter writer;

    @BeforeEach
    void setUp() {
        writer = new EmployeeWriter(objectMapper);
    }

    @Test
    @DisplayName("Should write chunk of employees successfully")
    void shouldWriteChunkSuccessfully() throws Exception {
        // Given
        EmployeeProcessed emp1 = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        EmployeeProcessed emp2 = createEmployee(2L, "Jane", "LA", "jane@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp1, emp2));

        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        when(objectWriter.writeValueAsString(any())).thenReturn("{\"employees\": [...]}");

        // When & Then
        assertThatCode(() -> writer.write(chunk)).doesNotThrowAnyException();

        verify(objectMapper).writerWithDefaultPrettyPrinter();
        verify(objectWriter).writeValueAsString(chunk);
    }

    @Test
    @DisplayName("Should handle empty chunk")
    void shouldHandleEmptyChunk() throws Exception {
        // Given
        Chunk<EmployeeProcessed> emptyChunk = new Chunk<>();

        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        when(objectWriter.writeValueAsString(any())).thenReturn("[]");

        // When & Then
        assertThatCode(() -> writer.write(emptyChunk)).doesNotThrowAnyException();

        verify(objectMapper).writerWithDefaultPrettyPrinter();
        verify(objectWriter).writeValueAsString(emptyChunk);
    }

    @Test
    @DisplayName("Should handle single employee chunk")
    void shouldHandleSingleEmployeeChunk() throws Exception {
        // Given
        EmployeeProcessed emp = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp));

        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        when(objectWriter.writeValueAsString(any())).thenReturn("{...}");

        // When
        writer.write(chunk);

        // Then
        verify(objectMapper, times(1)).writerWithDefaultPrettyPrinter();
        verify(objectWriter, times(1)).writeValueAsString(chunk);
    }

    @Test
    @DisplayName("Should handle large chunk")
    void shouldHandleLargeChunk() throws Exception {
        // Given
        Chunk<EmployeeProcessed> chunk = new Chunk<>();
        for (int i = 1; i <= 100; i++) {
            chunk.add(createEmployee((long) i, "Employee" + i, "Location" + i, "emp" + i + "@yahoo.com"));
        }

        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        when(objectWriter.writeValueAsString(any())).thenReturn("{...large json...}");

        // When & Then
        assertThatCode(() -> writer.write(chunk)).doesNotThrowAnyException();
        assertThat(chunk.size()).isEqualTo(100);
    }

    @Test
    @DisplayName("Should use pretty printer for JSON formatting")
    void shouldUsePrettyPrinterForJsonFormatting() throws Exception {
        // Given
        EmployeeProcessed emp = createEmployee(1L, "Test", "Test City", "test@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp));

        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        when(objectWriter.writeValueAsString(any())).thenReturn("{\n  \"formatted\": \"json\"\n}");

        // When
        writer.write(chunk);

        // Then
        verify(objectMapper).writerWithDefaultPrettyPrinter();
    }

    private EmployeeProcessed createEmployee(Long id, String name, String location, String email) {
        EmployeeProcessed emp = new EmployeeProcessed();
        emp.setId(id);
        emp.setName(name);
        emp.setLocation(location);
        emp.setEmail(email);
        return emp;
    }
}
