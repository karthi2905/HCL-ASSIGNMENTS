package com.hcl.assignment7;

import com.hcl.assignment7.dto.CreateStudentRequest;
import com.hcl.assignment7.dto.StudentResponse;
import com.hcl.assignment7.entity.Student;
import com.hcl.assignment7.exception.DuplicateEmailException;
import com.hcl.assignment7.exception.StudentNotFoundException;
import com.hcl.assignment7.repository.StudentRepository;
import com.hcl.assignment7.service.GradeCalculator;
import com.hcl.assignment7.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StudentService using Mockito to mock StudentRepository.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceMockitoTest {

    @Mock
    private StudentRepository studentRepository;

    @Spy
    private GradeCalculator gradeCalculator = new GradeCalculator();

    @InjectMocks
    private StudentService studentService;

    @Test
    @DisplayName("registerStudent normalizes fields, computes grade, saves via repository, and returns DTO")
    void registerStudentSuccess() {
        CreateStudentRequest req = new CreateStudentRequest("  Diya Nair ", "DIYA@HCL.EDU", "ece", 75);
        when(studentRepository.existsByEmail("diya@hcl.edu")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> {
            Student s = inv.getArgument(0);
            s.setId(10L);
            return s;
        });

        StudentResponse response = studentService.registerStudent(req);

        assertEquals(10L, response.id());
        assertEquals("Diya Nair", response.name());
        assertEquals("diya@hcl.edu", response.email());
        assertEquals("ECE", response.department());
        assertEquals(75, response.marks());
        assertEquals("A", response.grade());

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).existsByEmail("diya@hcl.edu");
        verify(studentRepository).save(captor.capture());
        assertEquals("A", captor.getValue().getGrade());
        verify(gradeCalculator).computeLetterGrade(75);
        verifyNoMoreInteractions(studentRepository);
    }

    @Test
    @DisplayName("registerStudent rejects duplicate email without invoking repository save")
    void registerStudentDuplicateEmail() {
        CreateStudentRequest req = new CreateStudentRequest("Aarav", "aarav@hcl.edu", "CSE", 80);
        when(studentRepository.existsByEmail("aarav@hcl.edu")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> studentService.registerStudent(req));
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateMarks recalculates grade and persists updated entity")
    void updateMarksRecalculatesGrade() {
        Student existing = new Student(5L, "Rohan", "rohan@hcl.edu", "IT", 49, "F");
        when(studentRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(studentRepository.save(any(Student.class))).thenAnswer(inv -> inv.getArgument(0));

        StudentResponse updated = studentService.updateMarks(5L, 50);

        assertEquals(50, updated.marks());
        assertEquals("C", updated.grade());
        verify(studentRepository).findById(5L);
        verify(studentRepository).save(existing);
    }

    @Test
    @DisplayName("getStudentById and deleteStudent throw StudentNotFoundException when missing")
    void missingStudentThrowsNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(99L));
        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent(99L));
        verify(studentRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("listStudents filters by department when provided and fetches all when blank")
    void listStudentsDelegatesCorrectly() {
        Student cse = new Student(1L, "Aarav", "a@hcl.edu", "CSE", 92, "A+");
        when(studentRepository.findByDepartmentIgnoreCase("cse")).thenReturn(List.of(cse));
        when(studentRepository.findAll()).thenReturn(List.of(cse));

        assertEquals(1, studentService.listStudents(" cse ").size());
        assertEquals(1, studentService.listStudents(null).size());
        assertEquals(1, studentService.listStudents("   ").size());

        verify(studentRepository).findByDepartmentIgnoreCase("cse");
        verify(studentRepository, times(2)).findAll();
    }
}
