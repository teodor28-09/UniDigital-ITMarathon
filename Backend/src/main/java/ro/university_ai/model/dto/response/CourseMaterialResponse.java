package ro.university_ai.model.dto.response;
import java.time.LocalDateTime;
import java.util.UUID;
public record CourseMaterialResponse(
        UUID id,
        UUID courseId,
        String originalFilename,
        String contentType,
        long size,
        LocalDateTime createdAt
) {}
