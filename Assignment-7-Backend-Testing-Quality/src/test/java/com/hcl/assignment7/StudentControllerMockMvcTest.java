package com.hcl.assignment7;

import com.hcl.assignment7.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full Spring Boot MockMvc integration tests covering REST endpoints, H2 persistence,
 * validation errors, and ProblemDetail responses.
 */
@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDb() {
        studentRepository.deleteAll();
    }

    @Test
    @DisplayName("POST, GET, PATCH marks boundary 74->75, and DELETE student lifecycle via MockMvc")
    void fullStudentRestLifecycle() throws Exception {
        String createJson = """
                {
                  "name": "Aarav Sharma",
                  "email": "aarav@hcl.edu",
                  "department": "CSE",
                  "marks": 74
                }
                """;

        String location = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.grade").value("B"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        assertNotNull(location);

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aarav Sharma"))
                .andExpect(jsonPath("$.marks").value(74));

        mockMvc.perform(get("/api/v1/students").param("department", "cse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(patch(location + "/marks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"marks\":75}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(75))
                .andExpect(jsonPath("$.grade").value("A"));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Student Not Found"));
    }

    @Test
    @DisplayName("POST invalid payload returns 400 ProblemDetail with field errors and duplicate email returns 409")
    void validationAndConflictResponses() throws Exception {
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"bad\",\"department\":\"X\",\"marks\":105}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.errors", hasSize(greaterThanOrEqualTo(4))));

        String valid = "{\"name\":\"Meera\",\"email\":\"meera@hcl.edu\",\"department\":\"IT\",\"marks\":90}";
        mockMvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.grade").value("A+"));

        mockMvc.perform(post("/api/v1/students").contentType(MediaType.APPLICATION_JSON).content(valid))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate Email"));
    }

    @Test
    @DisplayName("GET /api/v1/students/grade-evaluation evaluates boundary 75 and rejects -1 with 400")
    void gradeEvaluationEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/students/grade-evaluation").param("marks", "75"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.letterGrade").value("A"))
                .andExpect(jsonPath("$.distinction").value(true));

        mockMvc.perform(get("/api/v1/students/grade-evaluation").param("marks", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid Argument"));
    }

    private static void assertNotNull(Object obj) {
        org.junit.jupiter.api.Assertions.assertNotNull(obj);
    }
}
