package com.example.patchapi.service;

import com.example.patchapi.controller.model.PersonPatch;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PersonSyncService {

  private static final Logger logger = LoggerFactory.getLogger(PersonSyncService.class);

  @Autowired private RestTemplate restTemplate;

  @Autowired private ObjectMapper objectMapper;

  /** Forward patch to external service using custom serialization */
  public void forwardPatchToExternalService(Long personId, PersonPatch patch) {
    try {
      // Serialize patch back to JSON (only modified/null fields)
      String patchJson = objectMapper.writeValueAsString(patch);

      logger.info("Forwarding patch for person {}: {}", personId, patchJson);

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      HttpEntity<String> entity = new HttpEntity<>(patchJson, headers);

      // For demo, we'll just log instead of making real HTTP call
      // In real scenario, replace with actual external service URL
      String externalApiUrl = "http://localhost:3000/api/persons/" + personId;

      logger.info("Would send PATCH to: {}", externalApiUrl);
      logger.info("Request body: {}", patchJson);

      ResponseEntity<String> response =
          restTemplate.exchange(externalApiUrl, HttpMethod.PATCH, entity, String.class);
      logger.info("External service response: {}", response.getStatusCode());

    } catch (Exception e) {
      logger.error("Failed to forward patch to external service", e);
      throw new RuntimeException("Failed to forward patch to external service", e);
    }
  }

  /** Forward patch using original JSON (100% identical) */
  public void forwardOriginalPatchToExternalService(Long personId, PersonPatch patch) {
    try {
      String originalJson = patch.getOriginalJson();

      logger.info("Forwarding original patch for person {}: {}", personId, originalJson);

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);

      HttpEntity<String> entity = new HttpEntity<>(originalJson, headers);

      String externalApiUrl = "http://localhost:3000/api/persons/" + personId;

      logger.info("Would send PATCH to: {}", externalApiUrl);
      logger.info("Original request body: {}", originalJson);

      ResponseEntity<String> response =
          restTemplate.exchange(externalApiUrl, HttpMethod.PATCH, entity, String.class);
      logger.info("External service response: {}", response.getStatusCode());

    } catch (Exception e) {
      logger.error("Failed to forward original patch to external service", e);
      throw new RuntimeException("Failed to forward original patch to external service", e);
    }
  }
}
