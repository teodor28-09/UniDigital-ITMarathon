package ro.university_ai.model.dto.response;
import java.util.UUID;
public record StudentResourceBalanceResponse(
        UUID courseId,
        String courseName,
        long tokenBalance,
        long vpsBalance
) {}
