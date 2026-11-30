
package software.ulpgc.controlpresence.application.usecase.people;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.ports.out.PersonRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PeopleServiceTest {

    private FakePersonRepository repository;
    private PeopleService service;

    @BeforeEach
    void setUp() {
        repository = new FakePersonRepository();
        service = new PeopleService(repository);
    }

    @Test
    void shouldFindPersonById() {
        Person person = createPerson();
        repository.save(person);

        Optional<Person> result = service.findById(person.id());

        assertEquals(Optional.of(person), result);
    }

    @Test
    void shouldReturnEmptyWhenPersonDoesNotExist() {
        Optional<Person> result = service.findById(UUID.randomUUID());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAllPeople() {
        Person first = createPerson();
        Person second = new Person(
                UUID.randomUUID(),
                "EMP-002",
                "Second Person"
        );

        repository.save(first);
        repository.save(second);

        List<Person> result = service.findAll();

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
    }

    @Test
    void shouldSaveNewPerson() {
        Person person = createPerson();

        Person result = service.save(person);

        assertEquals(person, result);
        assertEquals(Optional.of(person), service.findById(person.id()));
    }

    @Test
    void shouldUpdateExistingPerson() {
        UUID id = UUID.randomUUID();

        Person original = new Person(
                id,
                "EMP-001",
                "Original Name"
        );

        Person updated = new Person(
                id,
                "EMP-001",
                "Updated Name"
        );

        service.save(original);
        Person result = service.save(updated);

        assertEquals(updated, result);
        assertEquals(Optional.of(updated), service.findById(id));
        assertEquals(1, service.findAll().size());
    }

    @Test
    void shouldDeleteExistingPerson() {
        Person person = createPerson();
        service.save(person);

        boolean result = service.deleteById(person.id());

        assertTrue(result);
        assertTrue(service.findById(person.id()).isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistingPerson() {
        boolean result = service.deleteById(UUID.randomUUID());

        assertFalse(result);
    }

    @Test
    void shouldRejectNullPersonWhenSaving() {
        assertThrows(
                NullPointerException.class,
                () -> service.save(null)
        );
    }

    @Test
    void shouldRejectNullIdWhenSearching() {
        assertThrows(
                NullPointerException.class,
                () -> service.findById(null)
        );
    }

    @Test
    void shouldRejectNullIdWhenDeleting() {
        assertThrows(
                NullPointerException.class,
                () -> service.deleteById(null)
        );
    }

    private Person createPerson() {
        return new Person(
                UUID.randomUUID(),
                "EMP-001",
                "Test Person"
        );
    }

    private static class FakePersonRepository
            implements PersonRepository {

        private final Map<UUID, Person> people = new HashMap<>();

        @Override
        public Optional<Person> findById(UUID id) {
            return Optional.ofNullable(people.get(id));
        }

        @Override
        public List<Person> findAll() {
            return List.copyOf(people.values());
        }

        @Override
        public Person save(Person person) {
            people.put(person.id(), person);
            return person;
        }

        @Override
        public boolean deleteById(UUID id) {
            return people.remove(id) != null;
        }
    }
}
