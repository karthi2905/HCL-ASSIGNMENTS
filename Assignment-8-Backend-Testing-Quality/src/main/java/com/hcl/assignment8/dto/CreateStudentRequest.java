package com.hcl.assignment8.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateStudentRequest(
        @NotBlank(message = "Name must not be blank")
        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        String name,

        @NotBlank(message = "Email must not be blank")
        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Department must not be blank")
        @Size(min = 2, max = 40, message = "Department must be between 2 and 40 characters")
        String department,

        @Min(value = 0, message = "Marks must be >= 0")
        @Max(value = 100, message = "Marks must be <= 100")
        int marks
) {
}
