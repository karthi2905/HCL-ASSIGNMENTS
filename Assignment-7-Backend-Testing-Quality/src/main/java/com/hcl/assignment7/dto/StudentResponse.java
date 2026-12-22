package com.hcl.assignment7.dto;

import com.hcl.assignment7.entity.Student;

/**
 * Response DTO returned by Student REST endpoints.
 */
public record StudentResponse(
        Long id,
        String name,
        String email,
        String department,
        int marks,
        String grade
) {
    public static StudentResponse fromEntity(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getDepartment(),
                student.getMarks(),
                student.getGrade()
        );
    }
}
