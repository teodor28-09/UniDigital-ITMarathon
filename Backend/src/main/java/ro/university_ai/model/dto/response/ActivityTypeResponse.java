package ro.university_ai.model.dto.response;

import java.util.UUID;

public record ActivityTypeResponse(
        UUID id,
        String name,
        int tokensRequired,
        boolean isActive
) {}

