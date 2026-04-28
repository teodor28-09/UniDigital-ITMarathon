package ro.university_ai.model.dto.response;

import ro.university_ai.model.enums.RequestStatus;
import ro.university_ai.model.enums.ResourceType;

import java.time.LocalDateTime;
import java.util.UUID;

public record ResourceRequestResponse(
        UUID id,
        UUID courseId,
        String courseName,
        UUID studentId,
        String studentName,
        ResourceType resourceType,
        long amountRequested,
        RequestStatus status,
        String professorNote,
        String adminNote,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
