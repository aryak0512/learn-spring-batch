package com.aryak.learn.processors;


import com.aryak.learn.model.Person;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class PersonProcessor implements ItemProcessor<Person, Person> {
    @Override
    public Person process(Person person) throws Exception {
        // Example: Skip invalid gender
        if ("Bigender".equalsIgnoreCase(person.getGender())) {
            // This will count as "filtered"
            return null;
        }

        // Example: Simulate an error to test skipCount
        if (person.getId() % 3 == 1) {
            throw new RuntimeException("Simulated processing error");
        }

        // Otherwise return unchanged
        return person;
    }
}
