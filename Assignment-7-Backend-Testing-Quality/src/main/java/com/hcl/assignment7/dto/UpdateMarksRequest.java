package com.hcl.assignment7.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Validated request DTO for updating a student's marks.
 */
public record UpdateMarksRequest(
        @NotNull(message = "Marks are required")
        @Min(value = 0, message = "Marks must be >= 0")
        @Max(value = 100, message = "Marks must be <= 100")
        Integer marks
) {
}
