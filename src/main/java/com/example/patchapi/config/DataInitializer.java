package com.example.patchapi.config;

import com.example.patchapi.entity.Person;
import com.example.patchapi.repository.PersonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

  @Autowired
  private PersonRepository personRepository;

  @Override
  public void run(String... args) throws Exception {
    // Initialize some test data
    if (personRepository.count() == 0) {
      Person person1 = new Person("Alice", "Johnson", "alice.johnson@company.com", 28, "+1-555-0123");
      Person person2 = new Person("Bob", "Smith", "bob.smith@company.com", 35, "+1-555-0456");
      Person person3 = new Person("Charlie", "Brown", "charlie.brown@company.com", 42, "+1-555-0789");

      personRepository.save(person1);
      personRepository.save(person2);
      personRepository.save(person3);

      System.out.println("Initialized test data:");
      System.out.println("- Person 1: " + person1);
      System.out.println("- Person 2: " + person2);
      System.out.println("- Person 3: " + person3);
    }
  }
}