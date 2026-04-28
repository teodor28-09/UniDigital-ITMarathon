package ro.university_ai.model.dto.response;
import ro.university_ai.model.enums.CourseStatus;
import java.time.LocalDateTime;
import java.util.UUID;
public record CourseResponse(
        UUID id,
        String name,
        String description,
        UUID professorId,
        String professorName,
        int maxStudents,
        long tokensPerStudent,
        long vpsPerStudent,
        long professorExtraTokens,
        long professorExtraVps,
        CourseStatus status,
        LocalDateTime createdAt
) {}
