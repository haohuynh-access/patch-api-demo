package com.example.patchapi.controller;

import com.example.patchapi.controller.model.PersonPatch;
import com.example.patchapi.entity.Person;
import com.example.patchapi.service.PersonService;
import com.example.patchapi.service.PersonSyncService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

  private static final Logger logger = LoggerFactory.getLogger(PersonController.class);

  @Autowired private PersonService personService;

  @Autowired private PersonSyncService personSyncService;

  @GetMapping
  public ResponseEntity<List<Person>> getAllPersons() {
    List<Person> persons = personService.getAllPersons();
    return ResponseEntity.ok(persons);
  }

  @GetMapping("/{id}")
  public ResponseEntity<Person> getPersonById(@PathVariable Long id) {
    try {
      Person person = personService.getPersonById(id);
      return ResponseEntity.ok(person);
    } catch (EntityNotFoundException e) {
      return ResponseEntity.notFound().build();
    }
  }

  @PostMapping
  public ResponseEntity<Person> createPerson(@RequestBody @Valid Person person) {
    Person createdPerson = personService.createPerson(person);
    return ResponseEntity.ok(createdPerson);
  }

  // Current implementation: RFC 7396 merge-patch+json
  @PatchMapping(value = "/{id}", consumes = "application/merge-patch+json")
  public ResponseEntity<Person> patchPerson(
      @PathVariable Long id, @RequestBody @Valid PersonPatch patch) {

    logger.info("Received RFC 7396 merge-patch request for person {}", id);
    logger.info("Patch details: {}", patch);
    logger.info("Modified fields: {}", patch.getModifiedFields());
    logger.info("Null fields: {}", patch.getNullFields());
    logger.info("Original JSON: {}", patch.getOriginalJson());

    try {
      // Update local person
      Person updatedPerson = personService.patchPerson(id, patch);

      // Forward patch to external service using custom serialization
      personSyncService.forwardPatchToExternalService(id, patch);

      // Also demonstrate forwarding original JSON
      personSyncService.forwardOriginalPatchToExternalService(id, patch);

      return ResponseEntity.ok(updatedPerson);

    } catch (EntityNotFoundException e) {
      return ResponseEntity.notFound().build();
    }
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deletePerson(@PathVariable Long id) {
    try {
      personService.deletePerson(id);
      return ResponseEntity.noContent().build();
    } catch (EntityNotFoundException e) {
      return ResponseEntity.notFound().build();
    }
  }
}
