
package software.ulpgc.controlpresence.ports.in.people;

import software.ulpgc.controlpresence.domain.model.Person;

/**
 * Defines the use case for saving people.
 */
public interface SavePersonUseCase {

    /**
     * Saves a new person or updates an existing one.
     *
     * @param person the person to save
     * @return the saved person
     */
    Person save(Person person);
}
