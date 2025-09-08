package com.example.patchapi.service;

import com.example.patchapi.controller.model.BasePatch;
import java.lang.reflect.Field;
import org.springframework.stereotype.Component;

@Component
public class MergePatchApplicator {

  public <T, P extends BasePatch> T applyMergePatch(T entity, P patch) {
    try {
      Class<?> entityClass = entity.getClass();
      Class<?> patchClass = patch.getClass();

      // Apply modified fields (non-null values)
      for (String fieldName : patch.getModifiedFields()) {
        Field patchField = patchClass.getDeclaredField(fieldName);
        Field entityField = entityClass.getDeclaredField(fieldName);

        patchField.setAccessible(true);
        entityField.setAccessible(true);

        Object value = patchField.get(patch);
        entityField.set(entity, value);
      }

      // Apply null fields (explicit nulls)
      for (String fieldName : patch.getNullFields()) {
        Field entityField = entityClass.getDeclaredField(fieldName);
        entityField.setAccessible(true);
        entityField.set(entity, null);
      }

      return entity;

    } catch (Exception e) {
      throw new RuntimeException("Failed to apply merge-patch", e);
    }
  }
}