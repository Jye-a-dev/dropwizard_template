package com.template.common;

import com.template.config.EnvConfig;
import jakarta.annotation.Priority;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Simple in-memory fixed-window rate limiter keyed by client IP address. */
@Provider
@Priority(Priorities.AUTHENTICATION - 100)
public class RateLimitFilter implements ContainerRequestFilter, ContainerResponseFilter {

  private static final String REMAINING_PROP = "com.template.rateLimitRemaining";
  private static final String RESET_PROP = "com.template.rateLimitReset";

  private final int maxRequests;
  private final long windowMillis;
  private final ConcurrentHashMap<String, WindowBucket> buckets = new ConcurrentHashMap<>();

  @Context private HttpServletRequest servletRequest;

  public RateLimitFilter(EnvConfig envConfig) {
    this.maxRequests = envConfig.rateLimitMax();
    this.windowMillis = envConfig.rateLimitWindowSeconds() * 1000L;
  }

  @Override
  public void filter(ContainerRequestContext requestContext) {
    String path = requestContext.getUriInfo().getPath();
    if (path.startsWith("docs") || path.startsWith("openapi") || path.startsWith("swagger")) {
      return;
    }

    String clientKey = resolveClientIp(requestContext);
    long now = System.currentTimeMillis();
    WindowBucket bucket =
        buckets.compute(
            clientKey,
            (key, existing) -> {
              if (existing == null || now - existing.windowStartMs >= windowMillis) {
                return new WindowBucket(now);
              }
              return existing;
            });

    int count = bucket.counter.incrementAndGet();
    int remaining = Math.max(0, maxRequests - count);
    long resetEpochSeconds =
        Instant.ofEpochMilli(bucket.windowStartMs + windowMillis).getEpochSecond();

    requestContext.setProperty(REMAINING_PROP, remaining);
    requestContext.setProperty(RESET_PROP, resetEpochSeconds);

    if (count > maxRequests) {
      requestContext.abortWith(
          Response.status(429)
              .type(MediaType.APPLICATION_JSON_TYPE)
              .header("X-RateLimit-Limit", maxRequests)
              .header("X-RateLimit-Remaining", 0)
              .header("X-RateLimit-Reset", resetEpochSeconds)
              .entity(ApiResponse.error("Too many requests. Please try again later."))
              .build());
    }
  }

  @Override
  public void filter(
      ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
    Object remaining = requestContext.getProperty(REMAINING_PROP);
    Object reset = requestContext.getProperty(RESET_PROP);
    if (remaining != null && reset != null) {
      responseContext.getHeaders().putSingle("X-RateLimit-Limit", maxRequests);
      responseContext.getHeaders().putSingle("X-RateLimit-Remaining", remaining);
      responseContext.getHeaders().putSingle("X-RateLimit-Reset", reset);
    }
  }

  private String resolveClientIp(ContainerRequestContext requestContext) {
    String forwarded = requestContext.getHeaderString("X-Forwarded-For");
    if (forwarded != null && !forwarded.isBlank()) {
      return forwarded.split(",")[0].trim();
    }
    if (servletRequest != null && servletRequest.getRemoteAddr() != null) {
      return servletRequest.getRemoteAddr();
    }
    return "unknown";
  }

  private static final class WindowBucket {
    private final long windowStartMs;
    private final AtomicInteger counter = new AtomicInteger(0);

    private WindowBucket(long windowStartMs) {
      this.windowStartMs = windowStartMs;
    }
  }
}
