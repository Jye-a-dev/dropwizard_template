package com.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.template.common.ApiResponse;
import com.template.common.GlobalExceptionMapper;
import com.template.common.JerseyValidationExceptionMapper;
import com.template.common.ValidationExceptionMapper;
import com.template.common.WebAppExceptionMapper;
import com.template.config.EnvConfig;
import com.template.modules.example.dto.CreateExampleRequest;
import com.template.modules.example.dto.UpdateExampleRequest;
import com.template.modules.example.models.ExampleItem;
import com.template.modules.example.resources.ExampleResource;
import com.template.modules.example.services.ExampleService;
import com.template.modules.health.HealthResource;
import io.dropwizard.testing.junit5.DropwizardExtensionsSupport;
import io.dropwizard.testing.junit5.ResourceExtension;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Integration tests for health and example CRUD endpoints using Dropwizard ResourceExtension. */
@ExtendWith(DropwizardExtensionsSupport.class)
class ExampleResourceTest {

  private static final ResourceExtension RESOURCES =
      ResourceExtension.builder()
          .addResource(new HealthResource(EnvConfig.load()))
          .addResource(new ExampleResource(new ExampleService()))
          .addProvider(GlobalExceptionMapper.class)
          .addProvider(JerseyValidationExceptionMapper.class)
          .addProvider(ValidationExceptionMapper.class)
          .addProvider(WebAppExceptionMapper.class)
          .build();

  @Test
  void healthEndpointReturnsUp() {
    Response response = RESOURCES.target("/api/health").request().get();
    assertEquals(200, response.getStatus());

    ApiResponse<Map<String, Object>> body = response.readEntity(new GenericType<>() {});
    assertTrue(body.success());
    assertEquals("UP", body.data().get("status"));
    assertNotNull(body.timestamp());
  }

  @Test
  void crudLifecycleWorksAndValidatesInput() {
    Response invalid =
        RESOURCES
            .target("/api/examples")
            .request()
            .post(Entity.json(new CreateExampleRequest(" ", null, false)));
    assertEquals(400, invalid.getStatus());
    ApiResponse<Object> invalidBody = invalid.readEntity(new GenericType<>() {});
    assertFalse(invalidBody.success());

    Response createdResp =
        RESOURCES
            .target("/api/examples")
            .request()
            .post(
                Entity.entity(
                    new CreateExampleRequest("Test Item", "Created in JUnit 5", false),
                    MediaType.APPLICATION_JSON_TYPE));
    assertEquals(201, createdResp.getStatus());
    ApiResponse<ExampleItem> createdBody = createdResp.readEntity(new GenericType<>() {});
    assertTrue(createdBody.success());
    String id = createdBody.data().id();
    assertNotNull(id);

    Response getResp = RESOURCES.target("/api/examples/" + id).request().get();
    assertEquals(200, getResp.getStatus());

    Response listResp = RESOURCES.target("/api/examples").request().get();
    assertEquals(200, listResp.getStatus());
    ApiResponse<List<ExampleItem>> listBody = listResp.readEntity(new GenericType<>() {});
    assertTrue(listBody.data().stream().anyMatch(item -> item.id().equals(id)));

    Response patchResp =
        RESOURCES
            .target("/api/examples/" + id)
            .request()
            .method("PATCH", Entity.json(new UpdateExampleRequest("Updated Item", null, true)));
    assertEquals(200, patchResp.getStatus());
    ApiResponse<ExampleItem> patchedBody = patchResp.readEntity(new GenericType<>() {});
    assertEquals("Updated Item", patchedBody.data().title());
    assertTrue(patchedBody.data().completed());

    Response deleteResp = RESOURCES.target("/api/examples/" + id).request().delete();
    assertEquals(200, deleteResp.getStatus());

    Response afterDelete = RESOURCES.target("/api/examples/" + id).request().get();
    assertEquals(404, afterDelete.getStatus());
  }
}
