package com.template.common;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;

/**
 * Standard API response envelope returned by all endpoints and error mappers.
 *
 * @param success whether the request succeeded
 * @param data response payload, or {@code null} on error
 * @param message human-readable status message
 * @param timestamp UTC timestamp of the response
 * @param <T> payload type
 */
public record ApiResponse<T>(
    boolean success,
    T data,
    String message,
    @JsonFormat(shape = JsonFormat.Shape.STRING) Instant timestamp) {

  public static <T> ApiResponse<T> ok(T data) {
    return new ApiResponse<>(true, data, "OK", Instant.now());
  }

  public static <T> ApiResponse<T> ok(T data, String message) {
    return new ApiResponse<>(true, data, message, Instant.now());
  }

  public static <T> ApiResponse<T> error(String message) {
    return new ApiResponse<>(false, null, message, Instant.now());
  }
}
