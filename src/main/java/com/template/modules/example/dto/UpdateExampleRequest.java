package com.template.modules.example.dto;

import jakarta.validation.constraints.Size;

/**
 * Request payload for partially updating an existing example item.
 *
 * @param title optional updated title between 2 and 100 characters
 * @param description optional updated description up to 500 characters
 * @param completed optional updated completion flag
 */
public record UpdateExampleRequest(
    @Size(min = 2, max = 100, message = "must be between 2 and 100 characters") String title,
    @Size(max = 500, message = "must not exceed 500 characters") String description,
    Boolean completed) {}
