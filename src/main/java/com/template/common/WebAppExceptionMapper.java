package com.template.common;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Translates JAX-RS {@link WebApplicationException} instances into {@link ApiResponse} JSON. */
@Provider
public class WebAppExceptionMapper implements ExceptionMapper<WebApplicationException> {

  @Override
  public Response toResponse(WebApplicationException exception) {
    Response original = exception.getResponse();
    int status =
        original != null
            ? original.getStatus()
            : Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
    String message =
        exception.getMessage() != null && !exception.getMessage().isBlank()
            ? exception.getMessage()
            : Response.Status.fromStatusCode(status) != null
                ? Response.Status.fromStatusCode(status).getReasonPhrase()
                : "Request error";
    return Response.status(status)
        .type(MediaType.APPLICATION_JSON_TYPE)
        .entity(ApiResponse.error(message))
        .build();
  }
}
