package com.hcl.assignment7.service;

import com.hcl.assignment7.dto.CreateStudentRequest;
import com.hcl.assignment7.dto.StudentResponse;
import com.hcl.assignment7.entity.Student;
import com.hcl.assignment7.exception.DuplicateEmailException;
import com.hcl.assignment7.exception.StudentNotFoundException;
import com.hcl.assignment7.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Business service managing student registration, lookups, grade computation, and deletions.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentService(StudentRepository studentRepository, GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    @Transactional
    public StudentResponse registerStudent(CreateStudentRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (studentRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }
        String grade = gradeCalculator.computeLetterGrade(request.marks());
        Student student = new Student(
                null,
                request.name().trim(),
                normalizedEmail,
                request.department().trim().toUpperCase(Locale.ROOT),
                request.marks(),
                grade
        );
        Student saved = studentRepository.save(student);
        return StudentResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listStudents(String department) {
        List<Student> students = (department == null || department.isBlank())
                ? studentRepository.findAll()
                : studentRepository.findByDepartmentIgnoreCase(department.trim());
        return students.stream()
                .map(StudentResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return StudentResponse.fromEntity(student);
    }

    @Transactional
    public StudentResponse updateMarks(Long id, int newMarks) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        String newGrade = gradeCalculator.computeLetterGrade(newMarks);
        student.setMarks(newMarks);
        student.setGrade(newGrade);
        Student saved = studentRepository.save(student);
        return StudentResponse.fromEntity(saved);
    }

    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
    }
}
