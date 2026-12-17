package com.template.modules.example.resources;

import com.template.common.ApiResponse;
import com.template.modules.example.dto.CreateExampleRequest;
import com.template.modules.example.dto.UpdateExampleRequest;
import com.template.modules.example.models.ExampleItem;
import com.template.modules.example.services.ExampleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

/** REST controller exposing CRUD endpoints for {@link ExampleItem} resources. */
@Path("/api/examples")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Examples", description = "CRUD endpoints for example items")
@SecurityRequirement(name = "BearerAuth")
public class ExampleResource {

  private final ExampleService exampleService;

  public ExampleResource(ExampleService exampleService) {
    this.exampleService = exampleService;
  }

  @GET
  @Operation(
      summary = "List example items",
      description = "Returns all example items ordered by creation time.")
  @SecurityRequirement(name = "BearerAuth")
  public ApiResponse<List<ExampleItem>> listExamples() {
    return ApiResponse.ok(exampleService.findAll(), "Fetched example items");
  }

  @GET
  @Path("/{id}")
  @Operation(
      summary = "Get example item by ID",
      description = "Returns a single example item matching the provided identifier.")
  @SecurityRequirement(name = "BearerAuth")
  public ApiResponse<ExampleItem> getExample(
      @Parameter(description = "Unique item identifier") @PathParam("id") String id) {
    return ApiResponse.ok(exampleService.findById(id), "Fetched example item");
  }

  @POST
  @Operation(
      summary = "Create example item",
      description = "Validates the request payload and creates a new example item.")
  @SecurityRequirement(name = "BearerAuth")
  public Response createExample(
      @Valid @NotNull(message = "Request body must not be null") CreateExampleRequest request) {
    ExampleItem created = exampleService.create(request);
    return Response.status(Response.Status.CREATED)
        .entity(ApiResponse.ok(created, "Example item created"))
        .build();
  }

  @PATCH
  @Path("/{id}")
  @Operation(
      summary = "Update example item",
      description = "Partially updates an existing example item by ID.")
  @SecurityRequirement(name = "BearerAuth")
  public ApiResponse<ExampleItem> updateExample(
      @Parameter(description = "Unique item identifier") @PathParam("id") String id,
      @Valid @NotNull(message = "Request body must not be null") UpdateExampleRequest request) {
    ExampleItem updated = exampleService.update(id, request);
    return ApiResponse.ok(updated, "Example item updated");
  }

  @DELETE
  @Path("/{id}")
  @Operation(
      summary = "Delete example item",
      description = "Deletes an existing example item by ID.")
  @SecurityRequirement(name = "BearerAuth")
  public ApiResponse<Map<String, Object>> deleteExample(
      @Parameter(description = "Unique item identifier") @PathParam("id") String id) {
    exampleService.delete(id);
    return ApiResponse.ok(Map.of("deleted", true, "id", id), "Example item deleted");
  }
}
