package com.hcl.assignment8.dto;

import com.hcl.assignment8.entity.Student;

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
