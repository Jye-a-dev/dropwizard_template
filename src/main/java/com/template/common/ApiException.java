package com.template.common;

import jakarta.ws.rs.core.Response.Status;

/** Domain exception carrying an HTTP status code for uniform error responses. */
public class ApiException extends RuntimeException {

  private final Status status;

  public ApiException(Status status, String message) {
    super(message);
    this.status = status;
  }

  public Status getStatus() {
    return status;
  }
}
