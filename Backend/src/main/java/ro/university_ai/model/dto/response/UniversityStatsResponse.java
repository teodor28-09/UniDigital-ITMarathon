package ro.university_ai.model.dto.response;
import java.util.List;
public record UniversityStatsResponse(
        long tokenPoolTotal,
        long tokenPoolAllocated,
        long tokenPoolAvailable,
        long tokensTotalConsumed,
        long vpsPoolTotal,
        long vpsPoolAllocated,
        long vpsPoolAvailable,
        long vpsTotalConsumed,
        int totalCourses,
        int activeCourses,
        int totalStudents,
        int totalEnrollments,
        List<CourseStatsResponse> courseStats
) {}
