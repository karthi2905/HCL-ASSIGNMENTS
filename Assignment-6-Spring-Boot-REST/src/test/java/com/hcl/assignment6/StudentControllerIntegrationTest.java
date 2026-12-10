package com.hcl.assignment6;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listsSeededStudentsAndFiltersByDepartment() throws Exception {
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));

        mockMvc.perform(get("/api/v1/students").param("department", "CSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].department", is("CSE")));
    }

    @Test
    void performsFullPostGetPutPatchDeleteLifecycle() throws Exception {
        String createJson = """
                {
                  "name": "Farah Khan",
                  "email": "farah.khan.test@hcl.edu",
                  "department": "IT",
                  "marks": 88,
                  "gpa": 8.75
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.name", is("Farah Khan")))
                .andExpect(jsonPath("$.active", is(true)))
                .andReturn();

        String location = created.getResponse().getHeader("Location");
        String createdId = location.substring(location.lastIndexOf('/') + 1);

        // GET by ID
        mockMvc.perform(get("/api/v1/students/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("farah.khan.test@hcl.edu")));

        // PUT full replacement
        String putJson = """
                {
                  "name": "Farah Khan Updated",
                  "email": "farah.khan.test@hcl.edu",
                  "department": "CSE",
                  "marks": 91,
                  "gpa": 9.05,
                  "active": true
                }
                """;
        mockMvc.perform(put("/api/v1/students/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(putJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Farah Khan Updated")))
                .andExpect(jsonPath("$.department", is("CSE")));

        // PATCH partial update (only marks & gpa)
        String patchJson = """
                {
                  "marks": 96,
                  "gpa": 9.50
                }
                """;
        mockMvc.perform(patch("/api/v1/students/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(patchJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Farah Khan Updated")))
                .andExpect(jsonPath("$.marks", is(96)))
                .andExpect(jsonPath("$.gpa", is(9.5)));

        // DELETE and verify 404 via @ControllerAdvice
        mockMvc.perform(delete("/api/v1/students/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/students/{id}", createdId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")));
    }

    @Test
    void controllerAdviceHandlesBeanValidationAndDuplicateEmail() throws Exception {
        String invalidJson = """
                {
                  "name": "",
                  "email": "not-an-email",
                  "department": "C",
                  "marks": 150,
                  "gpa": 12.0
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists())
                .andExpect(jsonPath("$.fieldErrors.gpa").exists());

        String duplicateEmailJson = """
                {
                  "name": "Clone Student",
                  "email": "aarav.sharma@hcl.edu",
                  "department": "CSE",
                  "marks": 80,
                  "gpa": 8.0
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateEmailJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")));
    }

    @Test
    void exposesOpenApiDocumentationSpec() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", is("Student Record REST API")))
                .andExpect(jsonPath("$.paths['/api/v1/students']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/students/{id}']").exists());
    }
}
