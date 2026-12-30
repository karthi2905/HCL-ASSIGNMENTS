package com.hcl.assignment9.patterns;

import java.util.List;
import java.util.Objects;

/**
 * BUILDER PATTERN use case:
 * Constructs an immutable EnrollmentReport with many optional parameters cleanly
 * without telescoping constructors or error-prone positional arguments.
 */
public final class EnrollmentReport {

    private final String studentName;
    private final String department;
    private final int semester;
    private final double tuitionFee;
    private final String scholarshipNote;
    private final List<String> courses;

    private EnrollmentReport(Builder builder) {
        this.studentName = builder.studentName;
        this.department = builder.department;
        this.semester = builder.semester;
        this.tuitionFee = builder.tuitionFee;
        this.scholarshipNote = builder.scholarshipNote;
        this.courses = List.copyOf(builder.courses);
    }

    public String summary() {
        return "EnrollmentReport[student=" + studentName
                + ", dept=" + department
                + ", sem=" + semester
                + ", fee=INR " + String.format("%.2f", tuitionFee)
                + ", courses=" + courses
                + ", note=" + scholarshipNote + "]";
    }

    public static Builder builder(String studentName, String department) {
        return new Builder(studentName, department);
    }

    public static final class Builder {
        private final String studentName;
        private final String department;
        private int semester = 1;
        private double tuitionFee = 0.0;
        private String scholarshipNote = "None";
        private List<String> courses = List.of();

        private Builder(String studentName, String department) {
            this.studentName = Objects.requireNonNull(studentName, "studentName must not be null");
            this.department = Objects.requireNonNull(department, "department must not be null");
        }

        public Builder semester(int semester) {
            this.semester = semester;
            return this;
        }

        public Builder tuitionFee(double tuitionFee) {
            this.tuitionFee = tuitionFee;
            return this;
        }

        public Builder scholarshipNote(String scholarshipNote) {
            this.scholarshipNote = scholarshipNote;
            return this;
        }

        public Builder courses(List<String> courses) {
            this.courses = Objects.requireNonNull(courses, "courses must not be null");
            return this;
        }

        public EnrollmentReport build() {
            if (semester < 1 || semester > 8) {
                throw new IllegalArgumentException("Semester must be between 1 and 8.");
            }
            if (tuitionFee < 0) {
                throw new IllegalArgumentException("Tuition fee cannot be negative.");
            }
            return new EnrollmentReport(this);
        }
    }
}
