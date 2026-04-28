package ro.university_ai.model.dto.response;
import ro.university_ai.model.enums.AuditAction;
import java.time.LocalDateTime;
import java.util.UUID;
public record AuditLogResponse(
        UUID id,
        UUID userId,
        String userEmail,
        String userRole,
        AuditAction action,
        String description,
        String entityType,
        String entityId,
        LocalDateTime createdAt
) {}
