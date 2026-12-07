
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


public class PeopleService implements
        ConsultPeopleUseCase,
        SavePersonUseCase,
        DeletePersonUseCase {

    private final PersonRepository personRepository;

    
    public PeopleService(PersonRepository personRepository) {
        this.personRepository = Objects.requireNonNull(
                personRepository,
                "Person repository cannot be null"
        );
    }

    
    @Override
    public Optional<Person> findById(UUID id) {
        Objects.requireNonNull(id, "Person ID cannot be null");
        return personRepository.findById(id);
    }

    
    @Override
    public List<Person> findAll() {
        return personRepository.findAll();
    }

    
    @Override
    public Person save(Person person) {
        Objects.requireNonNull(person, "Person cannot be null");
        return personRepository.save(person);
    }

    
    @Override
    public boolean deleteById(UUID id) {
        Objects.requireNonNull(id, "Person ID cannot be null");
        return personRepository.deleteById(id);
    }
}
