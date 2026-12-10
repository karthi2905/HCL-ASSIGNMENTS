package com.hcl.assignment6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to create a new student record")
public record CreateStudentRequest(
        @Schema(example = "Aarav Sharma")
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @Schema(example = "aarav.sharma@hcl.edu")
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        String email,

        @Schema(example = "CSE")
        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 50, message = "Department must be between 2 and 50 characters")
        String department,

        @Schema(example = "92")
        @NotNull(message = "Marks are required")
        @Min(value = 0, message = "Marks must be at least 0")
        @Max(value = 100, message = "Marks cannot exceed 100")
        Integer marks,

        @Schema(example = "9.15")
        @NotNull(message = "GPA is required")
        @DecimalMin(value = "0.0", message = "GPA must be at least 0.0")
        @DecimalMax(value = "10.0", message = "GPA cannot exceed 10.0")
        Double gpa
) {
}
