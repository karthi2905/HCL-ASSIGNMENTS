package com.hcl.assignment7.repository;

import com.hcl.assignment7.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Student persistence.
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    Optional<Student> findByEmail(String email);

    List<Student> findByDepartmentIgnoreCase(String department);
}
