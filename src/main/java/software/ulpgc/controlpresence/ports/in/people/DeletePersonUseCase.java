
package software.ulpgc.controlpresence.ports.in.people;

import java.util.UUID;


public interface DeletePersonUseCase {

    
    boolean deleteById(UUID id);
}
