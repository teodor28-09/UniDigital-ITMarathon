package ro.university_ai.model.dto.response;
import java.time.LocalDateTime;
import java.util.UUID;
public record TokenConsumptionResponse(
        UUID id,
        UUID activityTypeId,
        String activityTypeName,
        int quantity,
        long tokensConsumed,
        LocalDateTime createdAt
) {}
