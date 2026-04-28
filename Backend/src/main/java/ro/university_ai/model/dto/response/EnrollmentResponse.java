package ro.university_ai.model.dto.response;
import java.time.LocalDateTime;
import java.util.UUID;
public record EnrollmentResponse(
        UUID courseId,
        String courseName,
        String professorName,
        int maxStudents,
        long enrolledCount,
        LocalDateTime enrolledAt
) {}
