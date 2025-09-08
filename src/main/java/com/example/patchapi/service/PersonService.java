package com.example.patchapi.service;

import com.example.patchapi.controller.model.PersonPatch;
import com.example.patchapi.entity.Person;
import com.example.patchapi.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class PersonService {

  private final PersonRepository personRepository;
  private final MergePatchApplicator patchApplicator;

  public List<Person> getAllPersons() {
    return personRepository.findAll();
  }

  public Person getPersonById(Long id) {
    return personRepository
        .findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Person not found with id: " + id));
  }

  public Person createPerson(Person person) {
    return personRepository.save(person);
  }

  public Person patchPerson(Long id, PersonPatch patch) {
    Person existingPerson =
        personRepository
            .findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Person not found with id: " + id));

    // Always use merge-patch semantics
    patchApplicator.applyMergePatch(existingPerson, patch);

    return personRepository.save(existingPerson);
  }

  public void deletePerson(Long id) {
    if (!personRepository.existsById(id)) {
      throw new EntityNotFoundException("Person not found with id: " + id);
    }
    personRepository.deleteById(id);
  }
}
