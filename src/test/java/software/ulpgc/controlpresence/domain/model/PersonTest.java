
package software.ulpgc.controlpresence.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


class PersonTest {

    
    @Test
    void shouldCreatePersonWithValidData() {
        Person person = new Person(
                UUID.randomUUID(),
                "EMP001",
                "John Smith"
        );

        assertNotNull(person);
        assertEquals("EMP001", person.employeeNumber());
        assertEquals("John Smith", person.fullName());
    }

    
    @Test
    void shouldRejectNullId() {
        assertThrows(NullPointerException.class, () ->
                new Person(null, "EMP001", "John Smith")
        );
    }

    
    @Test
    void shouldRejectNullEmployeeNumber() {
        assertThrows(NullPointerException.class, () ->
                new Person(UUID.randomUUID(), null, "John Smith")
        );
    }

    
    @Test
    void shouldRejectBlankEmployeeNumber() {
        assertThrows(IllegalArgumentException.class, () ->
                new Person(UUID.randomUUID(), " ", "John Smith")
        );
    }

    
    @Test
    void shouldRejectNullFullName() {
        assertThrows(NullPointerException.class, () ->
                new Person(UUID.randomUUID(), "EMP001", null)
        );
    }

    
    @Test
    void shouldRejectBlankFullName() {
        assertThrows(IllegalArgumentException.class, () ->
                new Person(UUID.randomUUID(), "EMP001", " ")
        );
    }
}