package com.template.modules.example.models;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.Instant;

/**
 * Domain model representing an example resource item.
 *
 * @param id unique identifier
 * @param title short item title
 * @param description optional item description
 * @param completed completion flag
 * @param createdAt creation timestamp in UTC
 * @param updatedAt last modification timestamp in UTC
 */
public record ExampleItem(
    String id,
    String title,
    String description,
    boolean completed,
    @JsonFormat(shape = JsonFormat.Shape.STRING) Instant createdAt,
    @JsonFormat(shape = JsonFormat.Shape.STRING) Instant updatedAt) {}
