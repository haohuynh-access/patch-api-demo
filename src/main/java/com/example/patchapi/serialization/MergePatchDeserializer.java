package com.example.patchapi.serialization;

import com.example.patchapi.controller.model.BasePatch;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Type;

public class MergePatchDeserializer extends JsonDeserializer<BasePatch> {

  @Override
  public BasePatch deserialize(JsonParser parser, DeserializationContext context)
      throws IOException {

    // Read the raw JSON first
    JsonNode node = parser.getCodec().readTree(parser);
    String originalJson = node.toString();

    // Get target class using the most reliable method for Spring
    Class<? extends BasePatch> targetClass = getTargetClassFromCurrentName(parser, context);

    BasePatch patch = deserializeMergePatch(node, targetClass, context);
    patch.setOriginalJson(originalJson);

    return patch;
  }

  private Class<? extends BasePatch> getTargetClassFromCurrentName(JsonParser parser, DeserializationContext context)
      throws JsonProcessingException {

    try {
      // Get the current value being deserialized
      Object currentValue = parser.getCurrentValue();
      String currentName = parser.getCurrentName();

      if (currentValue != null && currentName != null) {
        // Find the field with the current name
        Field[] fields = currentValue.getClass().getDeclaredFields();
        for (Field field : fields) {
          if (field.getName().equals(currentName)) {
            Type fieldType = field.getGenericType();
            if (fieldType instanceof Class) {
              Class<?> fieldClass = (Class<?>) fieldType;
              if (BasePatch.class.isAssignableFrom(fieldClass)) {
                return (Class<? extends BasePatch>) fieldClass;
              }
            }
            break;
          }
        }
      }

      // Fallback: try to get from parser context
      if (parser.getParsingContext() != null && parser.getParsingContext().getCurrentValue() != null) {
        Object parentValue = parser.getParsingContext().getCurrentValue();
        if (parentValue instanceof BasePatch) {
          return (Class<? extends BasePatch>) parentValue.getClass();
        }
      }

      // If we still can't determine it, provide a helpful error with current context info
      throw new JsonProcessingException(
          String.format("Cannot determine target patch class. " +
                  "Current value: %s, Current name: %s, Context: %s. " +
                  "Make sure your @RequestBody parameter uses a specific patch type (e.g., PersonPatch) not BasePatch.",
              currentValue != null ? currentValue.getClass().getSimpleName() : "null",
              currentName,
              context.getContextualType()
          ),
          parser.getCurrentLocation()) {};

    } catch (Exception e) {
      throw new JsonProcessingException("Error determining target class: " + e.getMessage(), e) {};
    }
  }

  private <T extends BasePatch> T deserializeMergePatch(JsonNode node, Class<T> targetClass,
                                                        DeserializationContext context)
      throws IOException {
    try {
      T patch = targetClass.getDeclaredConstructor().newInstance();

      // Get the ObjectMapper from context - this uses YOUR Jackson configuration!
      ObjectMapper objectMapper = (ObjectMapper) context.getParser().getCodec();

      Field[] fields = targetClass.getDeclaredFields();

      for (Field field : fields) {
        String fieldName = field.getName();

        // Skip internal tracking fields
        if ("modifiedFields".equals(fieldName) ||
            "nullFields".equals(fieldName) ||
            "originalJson".equals(fieldName)) {
          continue;
        }

        // Get the JSON property name (handles snake_case conversion automatically)
        String jsonPropertyName = objectMapper.getPropertyNamingStrategy() != null
            ? objectMapper.getPropertyNamingStrategy().nameForField(null, null, fieldName)
            : fieldName;

        // Check if field is present in JSON
        JsonNode fieldNode = node.get(jsonPropertyName);
        if (fieldNode == null) {
          // Fallback to original field name if snake_case version not found
          fieldNode = node.get(fieldName);
        }

        if (fieldNode != null) {
          field.setAccessible(true);

          if (fieldNode.isNull()) {
            // Explicit null - mark for deletion
            field.set(patch, null);
            patch.markFieldAsNull(fieldName);
          } else {
            // Use ObjectMapper to convert value - this uses ALL your Jackson config!
            Object value = objectMapper.treeToValue(fieldNode, field.getType());
            field.set(patch, value);
            patch.markFieldAsModified(fieldName);
          }
        }
      }

      return patch;

    } catch (Exception e) {
      throw new JsonProcessingException("Failed to deserialize merge-patch for class: " + targetClass.getName(), e) {};
    }
  }
}