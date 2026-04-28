package ro.university_ai.model.dto.response;

public record CourseWithEnrollmentResponse(
        CourseResponse course,
        boolean enrolled,
        long enrolledCount
) {}

