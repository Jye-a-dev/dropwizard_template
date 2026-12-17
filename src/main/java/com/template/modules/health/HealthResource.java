package com.template.modules.health;

import com.template.common.ApiResponse;
import com.template.config.EnvConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;

/** Health check endpoint reporting service availability and runtime environment metadata. */
@Path("/api/health")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Health", description = "Service health and readiness endpoints")
public class HealthResource {

  private final EnvConfig envConfig;

  public HealthResource(EnvConfig envConfig) {
    this.envConfig = envConfig;
  }

  @GET
  @Operation(
      summary = "Check service health",
      description = "Returns the current application health status and runtime environment.")
  @SecurityRequirement(name = "BearerAuth")
  public ApiResponse<Map<String, Object>> getHealth() {
    Map<String, Object> payload =
        Map.of(
            "status",
            "UP",
            "environment",
            envConfig.appEnv(),
            "port",
            envConfig.port(),
            "version",
            "1.0.0");
    return ApiResponse.ok(payload, "Service is healthy");
  }
}
