package com.hcl.assignment8.controller;

import com.hcl.assignment8.dto.CreateStudentRequest;
import com.hcl.assignment8.dto.StudentResponse;
import com.hcl.assignment8.dto.UpdateMarksRequest;
import com.hcl.assignment8.service.GradeCalculator;
import com.hcl.assignment8.service.GradeCalculator.GradeEvaluation;
import com.hcl.assignment8.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST controller exposing student CRUD, marks recalculation, and grade evaluation endpoints.
 */
@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService studentService;
    private final GradeCalculator gradeCalculator;

    public StudentController(StudentService studentService, GradeCalculator gradeCalculator) {
        this.studentService = studentService;
        this.gradeCalculator = gradeCalculator;
    }

    @PostMapping
    public ResponseEntity<StudentResponse> register(@Valid @RequestBody CreateStudentRequest request) {
        StudentResponse created = studentService.registerStudent(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<StudentResponse> list(@RequestParam(required = false) String department) {
        return studentService.listStudents(department);
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @PatchMapping("/{id}/marks")
    public StudentResponse updateMarks(@PathVariable Long id, @Valid @RequestBody UpdateMarksRequest request) {
        return studentService.updateMarks(id, request.marks());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/grade-evaluation")
    public GradeEvaluation evaluateMarks(@RequestParam int marks) {
        return gradeCalculator.evaluate(marks);
    }
}
