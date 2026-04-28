package ro.university_ai.model.dto.response;

import ro.university_ai.model.enums.ResourceType;

import java.util.UUID;

public record ResourcePoolResponse(
        UUID id,
        ResourceType type,
        long totalAmount,
        long allocatedAmount,
        long availableAmount
) {}

