package com.example.patchapi.controller.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Data
public abstract class BasePatch {

  @JsonIgnore private final Set<String> modifiedFields = new HashSet<>();
  @JsonIgnore private final Set<String> nullFields = new HashSet<>();
  @JsonIgnore private String originalJson;

  public void markFieldAsModified(String fieldName) {
    modifiedFields.add(fieldName);
    nullFields.remove(fieldName);
  }

  public void markFieldAsNull(String fieldName) {
    nullFields.add(fieldName);
    modifiedFields.remove(fieldName);
  }

  public boolean isFieldModified(String fieldName) {
    return modifiedFields.contains(fieldName);
  }

  public boolean isFieldSetToNull(String fieldName) {
    return nullFields.contains(fieldName);
  }

  public boolean isFieldPresent(String fieldName) {
    return isFieldModified(fieldName) || isFieldSetToNull(fieldName);
  }

  public Set<String> getModifiedFields() {
    return Collections.unmodifiableSet(modifiedFields);
  }

  public Set<String> getNullFields() {
    return Collections.unmodifiableSet(nullFields);
  }

  public Set<String> getAllPresentFields() {
    Set<String> allFields = new HashSet<>(modifiedFields);
    allFields.addAll(nullFields);
    return Collections.unmodifiableSet(allFields);
  }

  public void clearModifiedFields() {
    modifiedFields.clear();
    nullFields.clear();
  }
}
