package com.template.modules.example.services;

import com.template.common.ApiException;
import com.template.modules.example.dto.CreateExampleRequest;
import com.template.modules.example.dto.UpdateExampleRequest;
import com.template.modules.example.models.ExampleItem;
import jakarta.ws.rs.core.Response.Status;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Thread-safe in-memory service managing {@link ExampleItem} CRUD operations. */
public class ExampleService {

  private final Map<String, ExampleItem> store = new ConcurrentHashMap<>();

  public ExampleService() {
    Instant now = Instant.now();
    String seedId = "1";
    store.put(
        seedId,
        new ExampleItem(
            seedId,
            "Sample Dropwizard Item",
            "Pre-seeded example item for quick verification",
            false,
            now,
            now));
  }

  public List<ExampleItem> findAll() {
    return store.values().stream().sorted(Comparator.comparing(ExampleItem::createdAt)).toList();
  }

  public ExampleItem findById(String id) {
    ExampleItem item = store.get(id);
    if (item == null) {
      throw new ApiException(Status.NOT_FOUND, "Example item not found: " + id);
    }
    return item;
  }

  public ExampleItem create(CreateExampleRequest request) {
    String id = UUID.randomUUID().toString();
    Instant now = Instant.now();
    ExampleItem created =
        new ExampleItem(
            id,
            request.title().trim(),
            request.description() == null ? null : request.description().trim(),
            Boolean.TRUE.equals(request.completed()),
            now,
            now);
    store.put(id, created);
    return created;
  }

  public ExampleItem update(String id, UpdateExampleRequest request) {
    ExampleItem existing = findById(id);
    if (request.title() != null && request.title().isBlank()) {
      throw new ApiException(Status.BAD_REQUEST, "title must not be blank");
    }
    String nextTitle = request.title() != null ? request.title().trim() : existing.title();
    String nextDescription =
        request.description() != null ? request.description().trim() : existing.description();
    boolean nextCompleted =
        request.completed() != null ? request.completed() : existing.completed();

    ExampleItem updated =
        new ExampleItem(
            existing.id(),
            nextTitle,
            nextDescription,
            nextCompleted,
            existing.createdAt(),
            Instant.now());
    store.put(id, updated);
    return updated;
  }

  public void delete(String id) {
    ExampleItem removed = store.remove(id);
    if (removed == null) {
      throw new ApiException(Status.NOT_FOUND, "Example item not found: " + id);
    }
  }
}
