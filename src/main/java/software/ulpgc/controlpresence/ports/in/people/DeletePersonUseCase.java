
package software.ulpgc.controlpresence.ports.in.people;

import java.util.UUID;

/**
 * Defines the use case for deleting people.
 */
public interface DeletePersonUseCase {

    /**
     * Deletes a person by their identifier.
     *
     * @param id the person's identifier
     * @return true if the person was deleted, false otherwise
     */
    boolean deleteById(UUID id);
}
