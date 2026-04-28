package ro.university_ai.controller;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import ro.university_ai.model.dto.response.*;
import ro.university_ai.model.enums.AuditAction;
import ro.university_ai.service.AuditService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {
    private final AuditService auditService;
    // ── Audit logs ────────────────────────────────────────────────────────────
    @GetMapping("/logs")
    public Page<AuditLogResponse> getLogs(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String userEmail,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        return auditService.getLogs(page, size, userEmail, action, from, to);
    }
    // ── Statistics ────────────────────────────────────────────────────────────
    @GetMapping("/students")
    public List<UserResponse> getStudentsForDropdown() {
        return auditService.getStudentsForDropdown();
    }
    @GetMapping("/stats/student/{studentId}")
    public List<StudentStatsResponse> getStudentStats(@PathVariable UUID studentId) {
        return auditService.getStudentStatsAllCourses(studentId);
    }
    @GetMapping("/stats/course/{courseId}")
    public CourseStatsResponse getCourseStats(@PathVariable UUID courseId) {
        return auditService.getCourseStats(courseId);
    }
    @GetMapping("/stats/university")
    public UniversityStatsResponse getUniversityStats() {
        return auditService.getUniversityStats();
    }
}
