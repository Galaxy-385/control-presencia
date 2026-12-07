
package software.ulpgc.controlpresence.ports.in.people;

import software.ulpgc.controlpresence.domain.model.Person;


public interface SavePersonUseCase {

    
    Person save(Person person);
}
