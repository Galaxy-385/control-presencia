
package software.ulpgc.controlpresence.application.usecase.people;

import software.ulpgc.controlpresence.domain.model.Person;
import software.ulpgc.controlpresence.ports.in.people.ConsultPeopleUseCase;
import software.ulpgc.controlpresence.ports.in.people.DeletePersonUseCase;
import software.ulpgc.controlpresence.ports.in.people.SavePersonUseCase;
import software.ulpgc.controlpresence.ports.out.PersonRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Implements the use cases for managing registered people.
 */
public class PeopleService implements
        ConsultPeopleUseCase,
        SavePersonUseCase,
        DeletePersonUseCase {

    private final PersonRepository personRepository;

    /**
     * Creates the people service.
     *
     * @param personRepository repository used to manage people
     */
    public PeopleService(PersonRepository personRepository) {
        this.personRepository = Objects.requireNonNull(
                personRepository,
                "Person repository cannot be null"
        );
    }

    /**
     * Finds a person by their identifier.
     *
     * @param id the person's identifier
     * @return an optional containing the person if found
     */
    @Override
    public Optional<Person> findById(UUID id) {
        Objects.requireNonNull(id, "Person ID cannot be null");
        return personRepository.findById(id);
    }

    /**
     * Retrieves all registered people.
     *
     * @return all registered people
     */
    @Override
    public List<Person> findAll() {
        return personRepository.findAll();
    }

    /**
     * Saves a new person or updates an existing one.
     *
     * @param person the person to save
     * @return the saved person
     */
    @Override
    public Person save(Person person) {
        Objects.requireNonNull(person, "Person cannot be null");
        return personRepository.save(person);
    }

    /**
     * Deletes a person by their identifier.
     *
     * @param id the person's identifier
     * @return true if the person was deleted, false otherwise
     */
    @Override
    public boolean deleteById(UUID id) {
        Objects.requireNonNull(id, "Person ID cannot be null");
        return personRepository.deleteById(id);
    }
}
