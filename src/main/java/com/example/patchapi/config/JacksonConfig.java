package com.example.patchapi.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/** For detail please read README.md#jackson-configuration */
@Configuration
public class JacksonConfig {

  public static final String JSON_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
  public static final String JSON_DATE_FORMAT = "yyyy-MM-dd";

  public static final LocalDateTimeSerializer JSON_LOCAL_DATETIME_SERIALIZER =
      new LocalDateTimeSerializer(DateTimeFormatter.ofPattern(JSON_DATETIME_FORMAT));
  public static final LocalDateTimeDeserializer JSON_LOCAL_DATETIME_DESERIALIZER =
      new LocalDateTimeDeserializer(DateTimeFormatter.ofPattern(JSON_DATETIME_FORMAT));

  public static final LocalDateDeserializer JSON_LOCAL_DATE_DESERIALIZER =
      new LocalDateDeserializer(DateTimeFormatter.ofPattern(JSON_DATE_FORMAT));
  public static final LocalDateSerializer JSON_LOCAL_DATE_SERIALIZER =
      new LocalDateSerializer(DateTimeFormatter.ofPattern(JSON_DATE_FORMAT));

  public static final PropertyNamingStrategy JSON_SNAKE_CASE_STRATEGY =
      new PropertyNamingStrategies.SnakeCaseStrategy();

  // Custom serializer for Double to String conversion
  public static class DoubleToStringSerializer extends JsonSerializer<Double> {
    @Override
    public void serialize(Double value, JsonGenerator gen, SerializerProvider serializers)
        throws IOException {
      try {
        if (value == null) {
          gen.writeNull();
          return;
        }
        gen.writeString(BigDecimal.valueOf(value).toPlainString());
      } catch (IOException e) {
        throw e;
      }
    }
  }

  public static Jackson2ObjectMapperBuilder createJackson2ObjectMapper() {
    // Create module for Double (double to string) serialization
    var doubleSerializerModule = new SimpleModule();
    doubleSerializerModule.addSerializer(Double.class, new DoubleToStringSerializer());

    return new Jackson2ObjectMapperBuilder()
        // Add needed modules
        .modules(doubleSerializerModule)
        // Enable to fail on unknown properties to avoid silent failures
        .featuresToEnable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
        // To handle Json property names with snake case strategy
        .propertyNamingStrategy(JSON_SNAKE_CASE_STRATEGY)
        // To handle LocalDateTime serialization and deserialization
        .serializers(JSON_LOCAL_DATETIME_SERIALIZER, JSON_LOCAL_DATE_SERIALIZER)
        .deserializers(JSON_LOCAL_DATETIME_DESERIALIZER, JSON_LOCAL_DATE_DESERIALIZER);
  }

  @Bean
  public Jackson2ObjectMapperBuilder jackson2ObjectMapperBuilder() {
    return createJackson2ObjectMapper();
  }

  // Your MergePatchHttpMessageConverter integration
  @Bean
  public MergePatchHttpMessageConverter mergePatchHttpMessageConverter() {
    // Use the same ObjectMapper configuration as your main application
    ObjectMapper objectMapper = createJackson2ObjectMapper().build();
    return new MergePatchHttpMessageConverter(objectMapper);
  }
}