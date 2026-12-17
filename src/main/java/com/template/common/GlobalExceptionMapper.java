package com.template.common;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Catch-all mapper translating unexpected exceptions into {@link ApiResponse} payloads. */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

  private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionMapper.class);

  @Override
  public Response toResponse(Throwable exception) {
    if (exception instanceof ApiException apiException) {
      return Response.status(apiException.getStatus())
          .type(MediaType.APPLICATION_JSON_TYPE)
          .entity(ApiResponse.error(apiException.getMessage()))
          .build();
    }

    LOGGER.error("Unhandled exception processing request", exception);
    return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
        .type(MediaType.APPLICATION_JSON_TYPE)
        .entity(ApiResponse.error("Internal server error"))
        .build();
  }
}
