package com.hcl.assignment6.config;

import com.hcl.assignment6.entity.Student;
import com.hcl.assignment6.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedStudents(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.saveAll(List.of(
                        new Student("Aarav Sharma", "aarav.sharma@hcl.edu", "CSE", 92, 9.15, true),
                        new Student("Bhavya Nair", "bhavya.nair@hcl.edu", "ECE", 84, 8.40, true),
                        new Student("Chirag Patel", "chirag.patel@hcl.edu", "IT", 78, 7.85, true),
                        new Student("Divya Iyer", "divya.iyer@hcl.edu", "CSE", 95, 9.45, true),
                        new Student("Eshan Verma", "eshan.verma@hcl.edu", "MECH", 71, 7.10, true)
                ));
            }
        };
    }
}
