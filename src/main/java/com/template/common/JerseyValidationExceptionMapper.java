package com.template.common;

import io.dropwizard.jersey.validation.JerseyViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Overrides Dropwizard's default {@link JerseyViolationException} mapper so resource validation
 * failures return the uniform {@link ApiResponse} JSON envelope with HTTP 400.
 */
@Provider
public class JerseyValidationExceptionMapper implements ExceptionMapper<JerseyViolationException> {

  @Override
  public Response toResponse(JerseyViolationException exception) {
    return ValidationExceptionMapper.buildResponse(exception.getConstraintViolations());
  }
}
