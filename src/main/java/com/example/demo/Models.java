package com.example.demo;

public final class Models {
    private Models() {}

    public record Student(
            int id,
            String code,
            String fullName,
            String className,
            String email,
            String phone,
            String enrollmentDate
    ) {
        @Override
        public String toString() {
            return code + " - " + fullName;
        }
    }

    public record Teacher(
            int id,
            String code,
            String fullName,
            String subject,
            String department,
            String email,
            String phone
    ) {
        @Override
        public String toString() {
            return code + " - " + fullName + " (" + subject + ")";
        }
    }

    public record Grade(
            int id,
            int studentId,
            String studentName,
            Integer teacherId,
            String teacherName,
            String subject,
            double score,
            String term
    ) {}
}
