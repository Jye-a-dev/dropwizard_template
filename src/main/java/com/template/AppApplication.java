package com.template;

import com.codahale.metrics.health.HealthCheck;
import com.template.common.GlobalExceptionMapper;
import com.template.common.JerseyValidationExceptionMapper;
import com.template.common.RateLimitFilter;
import com.template.common.RequestIdFilter;
import com.template.common.SecurityHeadersFilter;
import com.template.common.SwaggerConfig;
import com.template.common.SwaggerDocsResource;
import com.template.common.ValidationExceptionMapper;
import com.template.common.WebAppExceptionMapper;
import com.template.config.EnvConfig;
import com.template.modules.example.resources.ExampleResource;
import com.template.modules.example.services.ExampleService;
import com.template.modules.health.HealthResource;
import io.dropwizard.configuration.SubstitutingSourceProvider;
import io.dropwizard.core.Application;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import org.apache.commons.text.StringSubstitutor;

/** Thin Dropwizard application entrypoint wiring configuration, bundles, filters, and modules. */
public class AppApplication extends Application<AppConfiguration> {

  private final EnvConfig envConfig;

  public AppApplication(EnvConfig envConfig) {
    this.envConfig = envConfig;
  }

  public static void main(String[] args) throws Exception {
    EnvConfig envConfig = EnvConfig.load();
    new AppApplication(envConfig).run(args);
  }

  @Override
  public String getName() {
    return "dropwizard-template";
  }

  @Override
  public void initialize(Bootstrap<AppConfiguration> bootstrap) {
    bootstrap.setConfigurationSourceProvider(
        new SubstitutingSourceProvider(
            bootstrap.getConfigurationSourceProvider(), new StringSubstitutor(envConfig::get)));
    bootstrap.addBundle(SwaggerConfig.createBundle());
  }

  @Override
  public void run(AppConfiguration configuration, Environment environment) {
    SwaggerConfig.registerCors(environment, envConfig);

    // Common filters & exception mappers
    environment.jersey().register(RequestIdFilter.class);
    environment.jersey().register(SecurityHeadersFilter.class);
    environment.jersey().register(new RateLimitFilter(envConfig));
    environment.jersey().register(GlobalExceptionMapper.class);
    environment.jersey().register(JerseyValidationExceptionMapper.class);
    environment.jersey().register(ValidationExceptionMapper.class);
    environment.jersey().register(WebAppExceptionMapper.class);

    // Documentation routes (/docs & /docs-json)
    environment.jersey().register(SwaggerDocsResource.class);

    // Feature modules
    environment.jersey().register(new HealthResource(envConfig));
    environment.jersey().register(new ExampleResource(new ExampleService()));

    environment
        .healthChecks()
        .register(
            "app",
            new HealthCheck() {
              @Override
              protected Result check() {
                return Result.healthy("Dropwizard API template is running");
              }
            });
  }
}
