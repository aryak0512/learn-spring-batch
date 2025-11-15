package com.aryak.learn.readers;

import com.aryak.learn.model.Employee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemReader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class EmployeeReader implements ItemReader<Employee> {

    private final List<String> lines;
    // have the reference to the data source - file
    private int count = 0;

    public EmployeeReader() throws IOException {
        // Use classpath resource instead of absolute path
        ClassPathResource resource = new ClassPathResource("employees.csv");
        lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        log.info("Loaded {} lines from employees.csv", lines.size());
    }

    @Override
    public Employee read() throws Exception {

        if (count < lines.size()) {
            String line = lines.get(count++);

            // Validate line is not empty
            if (line == null || line.trim().isEmpty()) {
                log.warn("Empty line encountered at position {}", count);
                return read(); // Skip empty lines
            }

            // Split and validate
            String[] columnValues = line.split(",");

            if (columnValues.length < 4) {
                log.error("Invalid CSV format at line {}: {}", count, line);
                throw new IllegalArgumentException("Invalid CSV format - expected 4 columns, got " + columnValues.length);
            }

            try {
                long id = Long.parseLong(columnValues[0].trim());
                String name = sanitizeCsvValue(columnValues[1].trim());
                String location = sanitizeCsvValue(columnValues[2].trim());
                String email = sanitizeCsvValue(columnValues[3].trim());

                // Basic email validation
                if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    log.warn("Invalid email format at line {}: {}", count, email);
                }

                return new Employee(id, name, location, email);
            } catch (NumberFormatException e) {
                log.error("Invalid ID format at line {}: {}", count, columnValues[0], e);
                throw new IllegalArgumentException("Invalid ID format at line " + count, e);
            }
        }

        return null; //EOF
    }

    /**
     * Sanitize CSV values to prevent CSV injection
     * Values starting with =, +, -, @ are potential formula injections
     */
    private String sanitizeCsvValue(String value) {
        if (value == null || value.isEmpty()) {
            return value;
        }

        char firstChar = value.charAt(0);
        if (firstChar == '=' || firstChar == '+' || firstChar == '-' || firstChar == '@') {
            log.warn("Potential CSV injection detected, sanitizing value: {}", value);
            return "'" + value; // Prefix with single quote to neutralize
        }

        return value;
    }
}
