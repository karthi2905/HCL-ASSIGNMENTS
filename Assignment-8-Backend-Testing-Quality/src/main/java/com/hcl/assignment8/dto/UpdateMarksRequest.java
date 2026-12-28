package com.hcl.assignment8.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record UpdateMarksRequest(
        @Min(value = 0, message = "Marks must be >= 0")
        @Max(value = 100, message = "Marks must be <= 100")
        int marks
) {
}
