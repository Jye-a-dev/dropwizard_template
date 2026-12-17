package com.template.common;

import io.dropwizard.views.common.View;
import io.swagger.v3.jaxrs2.integration.resources.BaseOpenApiResource;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.ServletConfig;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.nio.charset.StandardCharsets;

/**
 * Exposes Swagger UI at {@code /docs} and the OpenAPI 3 specification JSON at {@code /docs-json}.
 */
@Hidden
@Path("/")
public class SwaggerDocsResource extends BaseOpenApiResource {

  @Context private ServletConfig servletConfig;
  @Context private Application application;

  @GET
  @Path("docs")
  @Produces(MediaType.TEXT_HTML)
  public SwaggerDocsView getSwaggerUi() {
    return new SwaggerDocsView();
  }

  @GET
  @Path("docs/index.html")
  @Produces(MediaType.TEXT_HTML)
  public SwaggerDocsView getSwaggerUiIndex() {
    return new SwaggerDocsView();
  }

  @GET
  @Path("docs-json")
  @Produces(MediaType.APPLICATION_JSON)
  public Response getOpenApiJson(@Context HttpHeaders headers, @Context UriInfo uriInfo)
      throws Exception {
    return getOpenApi(headers, servletConfig, application, uriInfo, "json");
  }

  /** Freemarker view rendering Swagger UI pointed at {@code /docs-json}. */
  public static class SwaggerDocsView extends View {

    public SwaggerDocsView() {
      super("docs.ftl", StandardCharsets.UTF_8);
    }
  }
}
