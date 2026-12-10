package com.hcl.assignment6.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Student record representation returned by REST endpoints")
public record StudentResponse(
        @Schema(example = "1") Long id,
        @Schema(example = "Aarav Sharma") String name,
        @Schema(example = "aarav.sharma@hcl.edu") String email,
        @Schema(example = "CSE") String department,
        @Schema(example = "92") Integer marks,
        @Schema(example = "9.15") Double gpa,
        @Schema(example = "true") Boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
