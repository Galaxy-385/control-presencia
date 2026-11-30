
package software.ulpgc.controlpresence.ports.in.people;

import software.ulpgc.controlpresence.domain.model.Person;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines the use cases for consulting registered people.
 */
public interface ConsultPeopleUseCase {

    /**
     * Finds a person by their identifier.
     *
     * @param id the person's identifier
     * @return an optional containing the person if found
     */
    Optional<Person> findById(UUID id);

    /**
     * Retrieves all registered people.
     *
     * @return all registered people
     */
    List<Person> findAll();
}
