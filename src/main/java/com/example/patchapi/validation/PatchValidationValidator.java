package com.example.patchapi.validation;

import com.example.patchapi.controller.model.BasePatch;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;
import java.lang.reflect.Field;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;

public class PatchValidationValidator implements ConstraintValidator<ValidPatch, BasePatch> {

  @Autowired
  private Validator validator;

  @Override
  public boolean isValid(BasePatch patch, ConstraintValidatorContext context) {
    if (patch == null) return true;

    context.disableDefaultConstraintViolation();
    boolean isValid = true;

    // Validate modified fields (non-null values)
    for (String fieldName : patch.getModifiedFields()) {
      if (!validateField(patch, fieldName, context)) {
        isValid = false;
      }
    }

    // Validate null fields - check @NotNull constraints
    for (String fieldName : patch.getNullFields()) {
      if (!validateNullField(patch, fieldName, context)) {
        isValid = false;
      }
    }

    return isValid;
  }

  private boolean validateField(BasePatch patch, String fieldName, ConstraintValidatorContext context) {
    try {
      Set<ConstraintViolation<BasePatch>> violations =
          validator.validateProperty(patch, fieldName);

      for (ConstraintViolation<BasePatch> violation : violations) {
        context.buildConstraintViolationWithTemplate(violation.getMessage())
            .addPropertyNode(fieldName)
            .addConstraintViolation();
        return false;
      }
      return true;

    } catch (Exception e) {
      return true; // Skip if field doesn't exist
    }
  }

  private boolean validateNullField(BasePatch patch, String fieldName, ConstraintValidatorContext context) {
    try {
      // Check if this field has @NotNull annotation
      Field field = patch.getClass().getDeclaredField(fieldName);
      NotNull notNullAnnotation = field.getAnnotation(NotNull.class);

      if (notNullAnnotation != null) {
        // Field is marked @NotNull but user tried to set it to null
        String message = notNullAnnotation.message();
        context.buildConstraintViolationWithTemplate(message)
            .addPropertyNode(fieldName)
            .addConstraintViolation();
        return false;
      }

      return true; // Null is allowed for this field

    } catch (Exception e) {
      return true; // Skip if field doesn't exist
    }
  }
}
