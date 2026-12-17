package com.template.config;

import io.github.cdimascio.dotenv.Dotenv;
import java.util.Set;

/**
 * Loads and validates environment variables from the OS environment and optional {@code .env} file
 * at startup. OS environment variables take precedence over {@code .env} values.
 */
public final class EnvConfig {

  private static final Set<String> VALID_ENVS =
      Set.of("development", "test", "staging", "production");

  private final Dotenv dotenv;
  private final String appEnv;
  private final int port;
  private final String appUrl;
  private final String apiPrefix;
  private final String swaggerPath;
  private final String corsOrigin;
  private final int rateLimitMax;
  private final int rateLimitWindowSeconds;

  private EnvConfig(Dotenv dotenv) {
    this.dotenv = dotenv;
    this.appEnv = requireOneOf("APP_ENV", "development", VALID_ENVS);
    this.port = requirePort("PORT", 3000);
    this.appUrl = requireUrl("APP_URL", "http://localhost:" + this.port);
    this.apiPrefix = requireLeadingSlash("API_PREFIX", "/api");
    this.swaggerPath = requireLeadingSlash("SWAGGER_PATH", "/docs");
    this.corsOrigin = requireNonBlank("CORS_ORIGIN", "*");
    this.rateLimitMax = requirePositiveInt("RATE_LIMIT_MAX", 100);
    this.rateLimitWindowSeconds = requirePositiveInt("RATE_LIMIT_WINDOW_SECONDS", 60);
  }

  /**
   * Loads and validates environment configuration, failing fast if any value is invalid.
   *
   * @return validated {@link EnvConfig} instance
   */
  public static EnvConfig load() {
    Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
    return new EnvConfig(dotenv);
  }

  /**
   * Resolves a configuration variable, preferring OS environment variables over {@code .env}.
   *
   * @param key variable name
   * @return resolved value or {@code null} if unset
   */
  public String get(String key) {
    String sysVal = System.getenv(key);
    if (sysVal != null) {
      return sysVal;
    }
    return dotenv.get(key);
  }

  public String appEnv() {
    return appEnv;
  }

  public int port() {
    return port;
  }

  public String appUrl() {
    return appUrl;
  }

  public String apiPrefix() {
    return apiPrefix;
  }

  public String swaggerPath() {
    return swaggerPath;
  }

  public String corsOrigin() {
    return corsOrigin;
  }

  public int rateLimitMax() {
    return rateLimitMax;
  }

  public int rateLimitWindowSeconds() {
    return rateLimitWindowSeconds;
  }

  private String getOrDefault(String key, String defaultValue) {
    String value = get(key);
    if (value == null || value.isBlank()) {
      return defaultValue;
    }
    return value.trim();
  }

  private String requireNonBlank(String key, String defaultValue) {
    String value = getOrDefault(key, defaultValue);
    if (value == null || value.isBlank()) {
      throw new IllegalStateException("Environment variable " + key + " must not be blank");
    }
    return value;
  }

  private String requireOneOf(String key, String defaultValue, Set<String> allowed) {
    String value = requireNonBlank(key, defaultValue);
    if (!allowed.contains(value)) {
      throw new IllegalStateException(
          "Environment variable " + key + " must be one of " + allowed + ", got: " + value);
    }
    return value;
  }

  private int requirePort(String key, int defaultValue) {
    String raw = getOrDefault(key, String.valueOf(defaultValue));
    try {
      int parsed = Integer.parseInt(raw);
      if (parsed < 1 || parsed > 65535) {
        throw new IllegalStateException(
            "Environment variable " + key + " must be between 1 and 65535, got: " + parsed);
      }
      return parsed;
    } catch (NumberFormatException ex) {
      throw new IllegalStateException(
          "Environment variable " + key + " must be a valid integer, got: " + raw, ex);
    }
  }

  private int requirePositiveInt(String key, int defaultValue) {
    String raw = getOrDefault(key, String.valueOf(defaultValue));
    try {
      int parsed = Integer.parseInt(raw);
      if (parsed < 1) {
        throw new IllegalStateException(
            "Environment variable " + key + " must be a positive integer, got: " + parsed);
      }
      return parsed;
    } catch (NumberFormatException ex) {
      throw new IllegalStateException(
          "Environment variable " + key + " must be a valid integer, got: " + raw, ex);
    }
  }

  private String requireUrl(String key, String defaultValue) {
    String value = requireNonBlank(key, defaultValue);
    if (!value.startsWith("http://") && !value.startsWith("https://")) {
      throw new IllegalStateException(
          "Environment variable " + key + " must start with http:// or https://, got: " + value);
    }
    return value;
  }

  private String requireLeadingSlash(String key, String defaultValue) {
    String value = requireNonBlank(key, defaultValue);
    if (!value.startsWith("/")) {
      throw new IllegalStateException(
          "Environment variable " + key + " must start with '/', got: " + value);
    }
    return value;
  }
}
