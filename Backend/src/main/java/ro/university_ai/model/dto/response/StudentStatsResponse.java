package ro.university_ai.model.dto.response;
import java.util.List;
import java.util.UUID;
public record StudentStatsResponse(
        UUID studentId,
        String studentName,
        String studentEmail,
        UUID courseId,
        String courseName,
        long tokensAllocated,
        long tokensConsumed,
        long tokensRemaining,
        long vpsAllocated,
        long vpsConsumed,
        long vpsRemaining,
        int submissionsCount,
        List<TokenConsumptionResponse> consumptionHistory
) {}
