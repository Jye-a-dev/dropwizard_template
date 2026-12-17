package com.template.common;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import java.util.UUID;
import org.slf4j.MDC;

/** Propagates or generates {@code X-Request-ID} across request headers, MDC, and responses. */
@Provider
@Priority(Priorities.AUTHENTICATION - 200)
public class RequestIdFilter implements ContainerRequestFilter, ContainerResponseFilter {

  public static final String REQUEST_ID_HEADER = "X-Request-ID";
  private static final String REQUEST_ID_PROP = "com.template.requestId";
  private static final String MDC_KEY = "requestId";

  @Override
  public void filter(ContainerRequestContext requestContext) {
    String incoming = requestContext.getHeaderString(REQUEST_ID_HEADER);
    String requestId =
        incoming != null && !incoming.isBlank() ? incoming.trim() : UUID.randomUUID().toString();
    requestContext.setProperty(REQUEST_ID_PROP, requestId);
    requestContext.getHeaders().putSingle(REQUEST_ID_HEADER, requestId);
    MDC.put(MDC_KEY, requestId);
  }

  @Override
  public void filter(
      ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
    Object stored = requestContext.getProperty(REQUEST_ID_PROP);
    if (stored instanceof String requestId && !requestId.isBlank()) {
      responseContext.getHeaders().putSingle(REQUEST_ID_HEADER, requestId);
    }
    MDC.remove(MDC_KEY);
  }
}
