#!/bin/bash

# Base directory
BASE_DIR="src/main/java/com/example/patchapi"

# Create directories (mkdir -p creates parent directories and skips if exists)
echo "Creating directory structure..."
mkdir -p "$BASE_DIR/config"
mkdir -p "$BASE_DIR/controller"
mkdir -p "$BASE_DIR/entity"
mkdir -p "$BASE_DIR/exception"
mkdir -p "$BASE_DIR/patch"
mkdir -p "$BASE_DIR/repository"
mkdir -p "$BASE_DIR/serialization"
mkdir -p "$BASE_DIR/service"
mkdir -p "$BASE_DIR/validation"

# Function to create file if it doesn't exist
create_file_if_not_exists() {
    local file_path="$1"
    local content="$2"

    if [ ! -f "$file_path" ]; then
        echo "Creating $file_path"
        echo "$content" > "$file_path"
    else
        echo "Skipping $file_path (already exists)"
    fi
}

# Create main application file
create_file_if_not_exists "$BASE_DIR/PatchApiDemoApplication.java" "package com.example.patchapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PatchApiDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(PatchApiDemoApplication.class, args);
    }
}"

# Create config files
create_file_if_not_exists "$BASE_DIR/config/DataInitializer.java" "package com.example.patchapi.config;

import org.springframework.stereotype.Component;

@Component
public class DataInitializer {
    // Data initialization logic
}"

# Create controller files
create_file_if_not_exists "$BASE_DIR/controller/PersonController.java" "package com.example.patchapi.controller;

import org.springframework.web.bind.annotation.RestController;

@RestController
public class PersonController {
    // REST endpoints for Person operations
}"

# Create entity files
create_file_if_not_exists "$BASE_DIR/entity/Person.java" "package com.example.patchapi.entity;

import javax.persistence.Entity;

@Entity
public class Person {
    // Person domain model
}"

# Create exception files
create_file_if_not_exists "$BASE_DIR/exception/GlobalExceptionHandler.java" "package com.example.patchapi.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GlobalExceptionHandler {
    // Global exception handling
}"

# Create patch files
create_file_if_not_exists "$BASE_DIR/patch/BasePatch.java" "package com.example.patchapi.patch;

public abstract class BasePatch {
    // Base patch functionality
}"

create_file_if_not_exists "$BASE_DIR/patch/PersonPatch.java" "package com.example.patchapi.patch;

public class PersonPatch extends BasePatch {
    // Person-specific patch operations
}"

# Create repository files
create_file_if_not_exists "$BASE_DIR/repository/PersonRepository.java" "package com.example.patchapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {
    // Data access methods for Person
}"

# Create serialization files
create_file_if_not_exists "$BASE_DIR/serialization/MergePatchDeserializer.java" "package com.example.patchapi.serialization;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

public class MergePatchDeserializer extends JsonDeserializer<Object> {
    @Override
    public Object deserialize(JsonParser p, DeserializationContext ctxt) {
        // Custom deserialization logic for merge patches
        return null;
    }
}"

create_file_if_not_exists "$BASE_DIR/serialization/PatchSerializer.java" "package com.example.patchapi.serialization;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

public class PatchSerializer extends JsonSerializer<Object> {
    @Override
    public void serialize(Object value, JsonGenerator gen, SerializerProvider serializers) {
        // Custom serialization logic for patches
    }
}"

# Create service files
create_file_if_not_exists "$BASE_DIR/service/MergePatchApplicator.java" "package com.example.patchapi.service;

import org.springframework.stereotype.Service;

@Service
public class MergePatchApplicator {
    // Service for applying merge patches
}"

create_file_if_not_exists "$BASE_DIR/service/PersonService.java" "package com.example.patchapi.service;

import org.springframework.stereotype.Service;

@Service
public class PersonService {
    // Business logic for Person operations
}"

create_file_if_not_exists "$BASE_DIR/service/PersonSyncService.java" "package com.example.patchapi.service;

import org.springframework.stereotype.Service;

@Service
public class PersonSyncService {
    // Synchronization logic for Person entities
}"

# Create validation files
create_file_if_not_exists "$BASE_DIR/validation/ValidPatch.java" "package com.example.patchapi.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PatchValidationValidator.class)
public @interface ValidPatch {
    String message() default \"Invalid patch\";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}"

create_file_if_not_exists "$BASE_DIR/validation/PatchValidationValidator.java" "package com.example.patchapi.validation;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class PatchValidationValidator implements ConstraintValidator<ValidPatch, Object> {
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        // Validation logic for patches
        return true;
    }
}"

echo "Project structure setup complete!"
echo "All directories and files have been created (existing files were skipped)."