package com.example.patchapi.serialization;

import com.example.patchapi.controller.model.BasePatch;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.lang.reflect.Field;

public class PatchSerializer extends JsonSerializer<BasePatch> {

  @Override
  public void serialize(BasePatch patch, JsonGenerator gen, SerializerProvider serializers)
      throws IOException {

    gen.writeStartObject();

    try {
      Class<?> patchClass = patch.getClass();

      // Get ObjectMapper to use your naming strategy
      ObjectMapper objectMapper = (ObjectMapper) gen.getCodec();

      // Serialize modified fields (fields with actual values)
      for (String fieldName : patch.getModifiedFields()) {
        Field field = patchClass.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(patch);

        // Get JSON property name using your naming strategy
        String jsonPropertyName = objectMapper.getPropertyNamingStrategy() != null
            ? objectMapper.getPropertyNamingStrategy().nameForField(null, null, fieldName)
            : fieldName;

        // Use ObjectMapper to serialize the value - this uses ALL your Jackson config!
        gen.writeFieldName(jsonPropertyName);
        serializers.defaultSerializeValue(value, gen);
      }

      // Serialize null fields (fields explicitly set to null)
      for (String fieldName : patch.getNullFields()) {
        String jsonPropertyName = objectMapper.getPropertyNamingStrategy() != null
            ? objectMapper.getPropertyNamingStrategy().nameForField(null, null, fieldName)
            : fieldName;

        gen.writeNullField(jsonPropertyName);
      }

    } catch (Exception e) {
      throw new IOException("Failed to serialize patch", e);
    }

    gen.writeEndObject();
  }
}