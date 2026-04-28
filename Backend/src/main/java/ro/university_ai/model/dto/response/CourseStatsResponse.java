package ro.university_ai.model.dto.response;

import java.util.List;
import java.util.UUID;

public record CourseStatsResponse(
        UUID courseId,
        String courseName,
        String professorName,
        int maxStudents,
        int enrolledCount,
        long tokensAllocated,
        long tokensConsumed,
        long tokensRemaining,
        long vpsAllocated,
        long vpsConsumed,
        long vpsRemaining,
        List<StudentStatsResponse> studentStats
) {}
