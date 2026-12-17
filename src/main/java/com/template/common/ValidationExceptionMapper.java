package com.template.common;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Set;
import java.util.stream.Collectors;

/** Translates Jakarta Bean Validation failures into HTTP 400 {@link ApiResponse} payloads. */
@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

  @Override
  public Response toResponse(ConstraintViolationException exception) {
    return buildResponse(exception.getConstraintViolations());
  }

  static Response buildResponse(Set<ConstraintViolation<?>> violations) {
    String details =
        violations.stream()
            .map(ValidationExceptionMapper::formatViolation)
            .collect(Collectors.joining("; "));
    String message = details.isBlank() ? "Validation failed" : "Validation failed: " + details;
    return Response.status(Response.Status.BAD_REQUEST)
        .type(MediaType.APPLICATION_JSON_TYPE)
        .entity(ApiResponse.error(message))
        .build();
  }

  private static String formatViolation(ConstraintViolation<?> violation) {
    String path = violation.getPropertyPath() == null ? "" : violation.getPropertyPath().toString();
    int lastDot = path.lastIndexOf('.');
    String field = lastDot >= 0 ? path.substring(lastDot + 1) : path;
    return field.isBlank() ? violation.getMessage() : field + " " + violation.getMessage();
  }
}
