package com.hcl.assignment8.repository;

import com.hcl.assignment8.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    List<Student> findByDepartmentIgnoreCase(String department);
}
