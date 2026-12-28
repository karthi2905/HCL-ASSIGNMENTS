package com.hcl.assignment8;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.hcl.assignment8.dto.CreateStudentRequest;
import com.hcl.assignment8.dto.StudentResponse;
import com.hcl.assignment8.service.GradeCalculator;
import com.hcl.assignment8.service.GradeCalculator.GradeEvaluation;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Assignment 8 Demo Runner: Starts the Student & Grade API and exercises
 * boundary evaluations, student registration, marks recalculation, and validation errors.
 */
@SpringBootApplication
public class BackendTestingQualityApplication {

    private static final ObjectMapper PRETTY_JSON = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private static String pretty(String rawJson) {
        try {
            Object tree = PRETTY_JSON.readValue(rawJson, Object.class);
            return PRETTY_JSON.writeValueAsString(tree).replace("\n", "\n  ");
        } catch (JsonProcessingException ignored) {
            return rawJson;
        }
    }

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  ASSIGNMENT 8: BACKEND TESTING, BOUNDARY GRADING, MOCKITO, MOCKMVC & CODE QUALITY");
        System.out.println("====================================================================================\n");

        try (ConfigurableApplicationContext ctx = SpringApplication.run(BackendTestingQualityApplication.class, args)) {
            int port = Integer.parseInt(ctx.getEnvironment().getProperty("local.server.port", "8080"));
            RestClient client = RestClient.builder()
                    .requestFactory(new JdkClientHttpRequestFactory())
                    .baseUrl("http://localhost:" + port)
                    .build();

            System.out.println("=== 1. Boundary Marks Grade Evaluation (0, 49, 50, 74, 75, 100) ===");
            int[] boundaries = {0, 49, 50, 74, 75, 100};
            GradeCalculator calc = ctx.getBean(GradeCalculator.class);
            for (int m : boundaries) {
                GradeEvaluation ev = calc.evaluate(m);
                System.out.printf("  Marks=%3d -> Grade=%-2s | GPA=%4.1f | Passed=%-5s | Distinction=%s%n",
                        ev.marks(), ev.letterGrade(), ev.gpaPoints(), ev.passed(), ev.distinction());
            }

            ResponseEntity<StudentResponse> created = client.post()
                    .uri("/api/v1/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CreateStudentRequest("Aarav Sharma", "Aarav@HCL.EDU", "cse", 74))
                    .retrieve()
                    .toEntity(StudentResponse.class);
            StudentResponse createdBody = Objects.requireNonNull(created.getBody(), "Created student body must not be null");
            System.out.println("\n=== 2. POST /api/v1/students (201 Created + Location + Grade Calculation) ===");
            System.out.println("  Status: " + created.getStatusCode() + " | Location: " + created.getHeaders().getLocation());
            System.out.println("  Body  : " + createdBody);

            StudentResponse patched = client.patch()
                    .uri("/api/v1/students/" + createdBody.id() + "/marks")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"marks\":75}")
                    .retrieve()
                    .body(StudentResponse.class);
            System.out.println("\n=== 3. PATCH /api/v1/students/1/marks (Boundary 74 -> 75 Recalculation) ===");
            System.out.println("  Updated: " + patched);

            String err400 = client.post()
                    .uri("/api/v1/students")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body("{\"name\":\"\",\"email\":\"bad-email\",\"department\":\"X\",\"marks\":105}")
                    .exchange((req, res) -> res.getStatusCode().value() + "\n  "
                            + pretty(new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8)));
            System.out.println("\n=== 4. Validation Error (400 ProblemDetail) ===");
            System.out.println("  " + err400);
        }

        System.out.println("\n====================================================================================");
        System.out.println("  LIVE API VERIFICATION COMPLETED");
        System.out.println("====================================================================================");
    }
}
