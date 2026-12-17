package com.template.common;

import com.template.AppConfiguration;
import com.template.config.EnvConfig;
import io.dropwizard.core.setup.Environment;
import io.federecio.dropwizard.swagger.SwaggerBundle;
import io.federecio.dropwizard.swagger.SwaggerBundleConfiguration;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterRegistration;
import java.util.EnumSet;
import org.eclipse.jetty.servlets.CrossOriginFilter;

/** Central OpenAPI 3 definition, Swagger bundle setup, and Jetty CORS filter configuration. */
@OpenAPIDefinition(
    info =
        @Info(
            title = "Dropwizard API Template",
            version = "1.0.0",
            description =
                "Production-ready Dropwizard REST API template with Java 21, OpenAPI 3, "
                    + "Jakarta Validation, and Security Middleware"),
    servers = {@Server(url = "/")})
@SecurityScheme(
    name = "BearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT")
public final class SwaggerConfig {

  private SwaggerConfig() {}

  /**
   * Creates the {@link SwaggerBundle} wired to {@link AppConfiguration}.
   *
   * @return configured Swagger bundle
   */
  public static SwaggerBundle<AppConfiguration> createBundle() {
    return new SwaggerBundle<>() {
      @Override
      protected SwaggerBundleConfiguration getSwaggerBundleConfiguration(
          AppConfiguration configuration) {
        return configuration.getSwaggerBundleConfiguration();
      }
    };
  }

  /**
   * Registers Jetty {@link CrossOriginFilter} using {@code CORS_ORIGIN} from {@link EnvConfig}.
   *
   * @param environment Dropwizard environment
   * @param envConfig validated environment settings
   */
  public static void registerCors(Environment environment, EnvConfig envConfig) {
    FilterRegistration.Dynamic cors =
        environment.servlets().addFilter("CORS", CrossOriginFilter.class);
    cors.setInitParameter(CrossOriginFilter.ALLOWED_ORIGINS_PARAM, envConfig.corsOrigin());
    cors.setInitParameter(
        CrossOriginFilter.ALLOWED_HEADERS_PARAM,
        "X-Requested-With,Content-Type,Accept,Origin,Authorization,X-Request-ID");
    cors.setInitParameter(
        CrossOriginFilter.ALLOWED_METHODS_PARAM, "OPTIONS,GET,PUT,POST,PATCH,DELETE,HEAD");
    cors.setInitParameter(
        CrossOriginFilter.EXPOSED_HEADERS_PARAM,
        "X-Request-ID,X-RateLimit-Limit,X-RateLimit-Remaining,X-RateLimit-Reset");
    cors.setInitParameter(CrossOriginFilter.ALLOW_CREDENTIALS_PARAM, "true");
    cors.addMappingForUrlPatterns(EnumSet.allOf(DispatcherType.class), true, "/*");
  }
}
