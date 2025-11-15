package com.aryak.learn.writers;

import com.aryak.learn.model.EmployeeProcessed;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.batch.item.Chunk;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RabbitMqWriter Tests")
class RabbitMqWriterTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private ObjectMapper objectMapper;

    private RabbitMqWriter writer;

    @BeforeEach
    void setUp() {
        writer = new RabbitMqWriter(rabbitTemplate, objectMapper);
    }

    @Test
    @DisplayName("Should send employees to RabbitMQ successfully")
    void shouldSendEmployeesToRabbitMQSuccessfully() throws Exception {
        // Given
        EmployeeProcessed emp1 = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        EmployeeProcessed emp2 = createEmployee(2L, "Jane", "LA", "jane@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp1, emp2));

        String json1 = "{\"id\":1,\"name\":\"John\"}";
        String json2 = "{\"id\":2,\"name\":\"Jane\"}";

        when(objectMapper.writeValueAsString(emp1)).thenReturn(json1);
        when(objectMapper.writeValueAsString(emp2)).thenReturn(json2);

        // When
        writer.write(chunk);

        // Then
        verify(rabbitTemplate).convertAndSend(eq("employee_exchange"), eq("k1"), eq(json1));
        verify(rabbitTemplate).convertAndSend(eq("employee_exchange"), eq("k1"), eq(json2));
        verify(objectMapper, times(2)).writeValueAsString(any());
    }

    @Test
    @DisplayName("Should handle single employee")
    void shouldHandleSingleEmployee() throws Exception {
        // Given
        EmployeeProcessed emp = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp));

        String json = "{\"id\":1}";
        when(objectMapper.writeValueAsString(emp)).thenReturn(json);

        // When
        writer.write(chunk);

        // Then
        verify(rabbitTemplate, times(1)).convertAndSend("employee_exchange", "k1", json);
    }

    @Test
    @DisplayName("Should throw RuntimeException when RabbitMQ fails")
    void shouldThrowRuntimeExceptionWhenRabbitMQFails() throws Exception {
        // Given
        EmployeeProcessed emp = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp));

        when(objectMapper.writeValueAsString(any())).thenReturn("{...}");
        doThrow(new AmqpException("Connection failed"))
                .when(rabbitTemplate)
                .convertAndSend(anyString(), anyString(), anyString());

        // When & Then
        assertThatThrownBy(() -> writer.write(chunk))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Rabbit MQ exception");
    }

    @Test
    @DisplayName("Should serialize each employee to JSON")
    void shouldSerializeEachEmployeeToJson() throws Exception {
        // Given
        EmployeeProcessed emp1 = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        EmployeeProcessed emp2 = createEmployee(2L, "Jane", "LA", "jane@yahoo.com");
        EmployeeProcessed emp3 = createEmployee(3L, "Bob", "SF", "bob@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp1, emp2, emp3));

        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // When
        writer.write(chunk);

        // Then
        verify(objectMapper, times(3)).writeValueAsString(any());
        verify(rabbitTemplate, times(3)).convertAndSend(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("Should send messages to correct exchange and routing key")
    void shouldSendMessagesToCorrectExchangeAndRoutingKey() throws Exception {
        // Given
        EmployeeProcessed emp = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp));

        when(objectMapper.writeValueAsString(any())).thenReturn("{}");

        // When
        writer.write(chunk);

        // Then
        verify(rabbitTemplate).convertAndSend(
                eq("employee_exchange"),
                eq("k1"),
                anyString()
        );
    }

    @Test
    @DisplayName("Should handle empty chunk gracefully")
    void shouldHandleEmptyChunkGracefully() throws Exception {
        // Given
        Chunk<EmployeeProcessed> emptyChunk = new Chunk<>();

        // When
        writer.write(emptyChunk);

        // Then
        verify(rabbitTemplate, never()).convertAndSend(anyString(), anyString(), anyString());
        verify(objectMapper, never()).writeValueAsString(any());
    }

    @Test
    @DisplayName("Should continue processing if first message fails")
    void shouldThrowExceptionIfFirstMessageFails() throws Exception {
        // Given
        EmployeeProcessed emp1 = createEmployee(1L, "John", "NYC", "john@yahoo.com");
        EmployeeProcessed emp2 = createEmployee(2L, "Jane", "LA", "jane@yahoo.com");
        Chunk<EmployeeProcessed> chunk = new Chunk<>(Arrays.asList(emp1, emp2));

        when(objectMapper.writeValueAsString(any())).thenReturn("{}");
        doThrow(new AmqpException("Failed"))
                .when(rabbitTemplate)
                .convertAndSend(anyString(), anyString(), anyString());

        // When & Then
        assertThatThrownBy(() -> writer.write(chunk))
                .isInstanceOf(RuntimeException.class);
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
