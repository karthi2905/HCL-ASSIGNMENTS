package com.hcl.assignment6.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Request payload to partially update a student record (PATCH); only non-null fields are updated")
public record PatchStudentRequest(
        @Schema(example = "Aarav Sharma")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
        String name,

        @Schema(example = "aarav.updated@hcl.edu")
        @Email(message = "Email must be a valid email address")
        String email,

        @Schema(example = "AI-DS")
        @Size(min = 2, max = 50, message = "Department must be between 2 and 50 characters")
        @Pattern(regexp = ".*\\S.*", message = "Department must not be blank")
        String department,

        @Schema(example = "97")
        @Min(value = 0, message = "Marks must be at least 0")
        @Max(value = 100, message = "Marks cannot exceed 100")
        Integer marks,

        @Schema(example = "9.65")
        @DecimalMin(value = "0.0", message = "GPA must be at least 0.0")
        @DecimalMax(value = "10.0", message = "GPA cannot exceed 10.0")
        Double gpa,

        @Schema(example = "true")
        Boolean active
) {
}
