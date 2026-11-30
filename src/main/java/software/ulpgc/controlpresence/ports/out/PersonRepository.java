
package software.ulpgc.controlpresence.ports.out;

import software.ulpgc.controlpresence.domain.model.Person;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines the persistence operations for people.
 */
public interface PersonRepository {

    /**
     * Finds a person by their unique identifier.
     *
     * @param id the person's identifier
     * @return an optional containing the person if found
     */
    Optional<Person> findById(UUID id);

    /**
     * Retrieves all registered people.
     *
     * @return all people ordered by their name
     */
    List<Person> findAll();

    /**
     * Saves a person or updates an existing one.
     *
     * @param person the person to save
     * @return the saved person
     */
    Person save(Person person);

    /**
     * Deletes a person by their identifier.
     *
     * @param id the person's identifier
     * @return true if a person was deleted, false otherwise
     */
    boolean deleteById(UUID id);
}
