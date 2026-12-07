
package software.ulpgc.controlpresence.ports.in.people;

import software.ulpgc.controlpresence.domain.model.Person;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ConsultPeopleUseCase {

    
    Optional<Person> findById(UUID id);

    
    List<Person> findAll();
}
