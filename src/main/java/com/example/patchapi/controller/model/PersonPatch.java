package com.example.patchapi.controller.model;

import com.example.patchapi.serialization.MergePatchDeserializer;
import com.example.patchapi.serialization.PatchSerializer;
import com.example.patchapi.validation.ValidPatch;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ValidPatch
@JsonDeserialize(using = MergePatchDeserializer.class)
@JsonSerialize(using = PatchSerializer.class)
public class PersonPatch extends BasePatch {

  @NotNull(message = "First name cannot be null")
  @Size(min = 2, max = 50, message = "First name must be between 2 and 50 characters")
  private String firstName; // JSON: first_name (handled by your snake_case strategy)

  @Size(min = 2, max = 50, message = "Last name must be between 2 and 50 characters")
  private String lastName; // JSON: last_name

  @Email(message = "Email must be valid")
  private String email; // JSON: email

  @Min(value = 0, message = "Age must be positive")
  @Max(value = 150, message = "Age must be realistic")
  private Integer age; // JSON: age

  @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Phone number must be valid")
  private String phoneNumber; // JSON: phone_number

  // Your Jackson config handles these automatically:
  private Double salary; // JSON: salary (serialized as string by your DoubleToStringSerializer)

  private LocalDateTime createdAt; // JSON: created_at (formatted by your datetime serializer)

  private LocalDate birthDate; // JSON: birth_date (formatted by your date serializer)
}
