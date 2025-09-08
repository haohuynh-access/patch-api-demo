package com.example.patchapi.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.AbstractJackson2HttpMessageConverter;

public class MergePatchHttpMessageConverter extends AbstractJackson2HttpMessageConverter {

  public MergePatchHttpMessageConverter(ObjectMapper objectMapper) {
    super(objectMapper, MediaType.valueOf("application/merge-patch+json"));
  }

  @Override
  protected boolean canWrite(MediaType mediaType) {
    return false; // Only reading merge-patch requests, not writing responses
  }
}