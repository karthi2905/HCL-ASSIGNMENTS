package com.hcl.assignment6.service;

import com.hcl.assignment6.dto.CreateStudentRequest;
import com.hcl.assignment6.dto.PatchStudentRequest;
import com.hcl.assignment6.dto.StudentResponse;
import com.hcl.assignment6.dto.UpdateStudentRequest;
import com.hcl.assignment6.entity.Student;
import com.hcl.assignment6.exception.DuplicateEmailException;
import com.hcl.assignment6.exception.StudentNotFoundException;
import com.hcl.assignment6.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic layer mediating between REST controllers and JPA repositories.
 */
@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<StudentResponse> getAllStudents(String department) {
        List<Student> students = (department == null || department.isBlank())
                ? studentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                : studentRepository.findByDepartmentIgnoreCaseOrderByIdAsc(department.trim());
        return students.stream().map(this::toResponse).toList();
    }

    public StudentResponse getStudentById(Long id) {
        Student student = findOrThrow(id);
        return toResponse(student);
    }

    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        String email = request.email().trim().toLowerCase();
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }
        Student student = new Student(
                request.name().trim(),
                email,
                request.department().trim(),
                request.marks(),
                request.gpa(),
                Boolean.TRUE
        );
        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse updateStudent(Long id, UpdateStudentRequest request) {
        Student student = findOrThrow(id);
        String email = request.email().trim().toLowerCase();
        ensureEmailAvailableForId(email, id);

        student.setName(request.name().trim());
        student.setEmail(email);
        student.setDepartment(request.department().trim());
        student.setMarks(request.marks());
        student.setGpa(request.gpa());
        student.setActive(request.active());

        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse patchStudent(Long id, PatchStudentRequest request) {
        Student student = findOrThrow(id);

        if (request.name() != null) {
            student.setName(request.name().trim());
        }
        if (request.email() != null) {
            String email = request.email().trim().toLowerCase();
            ensureEmailAvailableForId(email, id);
            student.setEmail(email);
        }
        if (request.department() != null) {
            student.setDepartment(request.department().trim());
        }
        if (request.marks() != null) {
            student.setMarks(request.marks());
        }
        if (request.gpa() != null) {
            student.setGpa(request.gpa());
        }
        if (request.active() != null) {
            student.setActive(request.active());
        }

        return toResponse(studentRepository.save(student));
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = findOrThrow(id);
        studentRepository.delete(student);
    }

    private Student findOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailAvailableForId(String email, Long id) {
        studentRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateEmailException(email);
                });
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(
                s.getId(),
                s.getName(),
                s.getEmail(),
                s.getDepartment(),
                s.getMarks(),
                s.getGpa(),
                s.getActive(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}
