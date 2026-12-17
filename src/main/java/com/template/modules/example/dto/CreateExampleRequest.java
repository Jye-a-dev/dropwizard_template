package com.template.modules.example.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request payload for creating a new {@link com.template.modules.example.models.ExampleItem}.
 *
 * @param title required title between 2 and 100 characters
 * @param description optional description up to 500 characters
 * @param completed optional completion flag (defaults to {@code false})
 */
public record CreateExampleRequest(
    @NotBlank(message = "must not be blank")
        @Size(min = 2, max = 100, message = "must be between 2 and 100 characters")
        String title,
    @Size(max = 500, message = "must not exceed 500 characters") String description,
    Boolean completed) {}
