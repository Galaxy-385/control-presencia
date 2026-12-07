
package software.ulpgc.controlpresence.ports.out;

import software.ulpgc.controlpresence.domain.model.Person;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface PersonRepository {

    
    Optional<Person> findById(UUID id);

    
    List<Person> findAll();

    
    Person save(Person person);

    
    boolean deleteById(UUID id);
}
