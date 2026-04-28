package ro.university_ai.service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ro.university_ai.exception.BusinessException;
import ro.university_ai.exception.ErrorCode;
import ro.university_ai.model.dto.response.*;
import ro.university_ai.model.entity.*;
import ro.university_ai.model.enums.AuditAction;
import ro.university_ai.model.enums.CourseStatus;
import ro.university_ai.model.enums.ResourceType;
import ro.university_ai.model.enums.Role;
import ro.university_ai.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {
    private final AuditLogRepository               auditLogRepository;
    private final UserRepository                   userRepository;
    private final CourseRepository                 courseRepository;
    private final EnrollmentRepository             enrollmentRepository;
    private final StudentResourceBalanceRepository balanceRepository;
    private final SubmissionRepository             submissionRepository;
    private final TokenConsumptionLogRepository    consumptionLogRepository;
    private final ResourcePoolRepository           resourcePoolRepository;
    // ── Write ─────────────────────────────────────────────────────────────────
    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(User user, AuditAction action, String description, String entityType, String entityId) {
        try {
            AuditLog entry = AuditLog.builder()
                    .user(user)
                    .userEmail(user != null ? user.getEmail() : null)
                    .userRole(user != null ? user.getRole().name() : null)
                    .action(action)
                    .description(description)
                    .entityType(entityType)
                    .entityId(entityId)
                    .build();
            auditLogRepository.save(entry);
        } catch (Exception e) {
            log.error("Failed to write audit log: action={}, description={}", action, description, e);
        }
    }
    public void log(User user, AuditAction action, String description) {
        log(user, action, description, null, null);
    }
    // ── Read — audit logs ─────────────────────────────────────────────────────
    public Page<AuditLogResponse> getLogs(int page, int size, String userEmail,
                                          AuditAction action, LocalDateTime from, LocalDateTime to) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLog> logs;
        if (userEmail != null && !userEmail.isBlank()) {
            logs = auditLogRepository.findAllByUserEmailContainingIgnoreCaseOrderByCreatedAtDesc(userEmail, pageable);
        } else if (action != null) {
            logs = auditLogRepository.findAllByActionOrderByCreatedAtDesc(action, pageable);
        } else if (from != null && to != null) {
            logs = auditLogRepository.findAllByCreatedAtBetweenOrderByCreatedAtDesc(from, to, pageable);
        } else {
            logs = auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
        return logs.map(this::toAuditLogResponse);
    }

    // ── Students dropdown ─────────────────────────────────────────────────────

    public List<UserResponse> getStudentsForDropdown() {
        return userRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(u -> u.getRole() == Role.STUDENT)
                .map(u -> new UserResponse(u.getId(), u.getEmail(),
                        u.getFirstName(), u.getLastName(), u.getRole(), u.isActive()))
                .toList();
    }

    // ── Statistics — student level (all courses) ──────────────────────────────

    public List<StudentStatsResponse> getStudentStatsAllCourses(UUID studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, studentId.toString()));
        return enrollmentRepository.findAllByStudentOrderByEnrolledAtDesc(student)
                .stream()
                .map(e -> getStudentStats(studentId, e.getCourse().getId()))
                .toList();
    }
    // ── Statistics — student level ────────────────────────────────────────────
    public StudentStatsResponse getStudentStats(UUID studentId, UUID courseId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, studentId.toString()));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, courseId.toString()));
        StudentResourceBalance balance = balanceRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_ENROLLED));
        long tokensConsumed  = consumptionLogRepository.sumTokensConsumedByStudentAndCourse(student, course);
        long tokenBalance    = Math.max(0, balance.getTokenBalance());
        long tokensAllocated = tokensConsumed + tokenBalance; // initial alloc + any approved extras
        long vpsBalance      = Math.max(0, balance.getVpsBalance());
        long vpsAllocated    = vpsBalance;                    // VPS never consumed, total given = balance
        int  submissionsCount = submissionRepository
                .findAllByStudentAndCourseOrderByCreatedAtDesc(student, course).size();
        List<TokenConsumptionResponse> history = consumptionLogRepository
                .findAllByStudentAndCourseOrderByCreatedAtDesc(student, course)
                .stream().map(this::toConsumptionResponse).toList();
        return new StudentStatsResponse(
                student.getId(),
                student.getFirstName() + " " + student.getLastName(),
                student.getEmail(),
                course.getId(), course.getName(),
                tokensAllocated, tokensConsumed, tokenBalance,
                vpsAllocated, 0L, vpsBalance,
                submissionsCount, history
        );
    }
    // ── Statistics — course level ─────────────────────────────────────────────
    public CourseStatsResponse getCourseStats(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, courseId.toString()));
        long enrolledCount   = enrollmentRepository.countByCourse(course);
        long tokensConsumed  = consumptionLogRepository.sumTokensConsumedByCourse(course);
        long tokenBalance    = Math.max(0, balanceRepository.sumTokenBalanceByCourse(course));
        long tokensAllocated = tokensConsumed + tokenBalance; // total ever given across all students
        long vpsBalance      = Math.max(0, balanceRepository.sumVpsBalanceByCourse(course));
        long vpsAllocated    = vpsBalance;                    // VPS never consumed, total given = balance
        List<StudentStatsResponse> studentStats = balanceRepository.findAllByCourse(course)
                .stream()
                .map(b -> getStudentStats(b.getStudent().getId(), courseId))
                .toList();
        return new CourseStatsResponse(
                course.getId(), course.getName(),
                course.getProfessor().getFirstName() + " " + course.getProfessor().getLastName(),
                course.getMaxStudents(), (int) enrolledCount,
                tokensAllocated, tokensConsumed, tokenBalance,
                vpsAllocated, 0L, vpsBalance,
                studentStats
        );
    }
    // ── Statistics — university level ─────────────────────────────────────────
    public UniversityStatsResponse getUniversityStats() {
        ResourcePool tokenPool = resourcePoolRepository.findByType(ResourceType.TOKEN).orElse(null);
        ResourcePool vpsPool   = resourcePoolRepository.findByType(ResourceType.VPS).orElse(null);
        long tokensTotalConsumed = consumptionLogRepository.sumAllTokensConsumed();
        long vpsTotalDistributed = balanceRepository.sumAllVpsBalance();
        List<Course> allCourses  = courseRepository.findAllByOrderByCreatedAtDesc();
        long activeCourses       = allCourses.stream().filter(c -> c.getStatus() == CourseStatus.ACTIVE).count();
        long totalStudents       = userRepository.findAllByOrderByCreatedAtDesc().stream()
                                       .filter(u -> u.getRole() == Role.STUDENT).count();
        long totalEnrollments    = enrollmentRepository.count();
        List<CourseStatsResponse> courseStats = allCourses.stream()
                .filter(c -> c.getStatus() == CourseStatus.ACTIVE)
                .map(c -> getCourseStats(c.getId()))
                .toList();
        long tokenPoolAvailable = tokenPool != null ? Math.max(0, tokenPool.getAvailableAmount()) : 0;
        long vpsPoolAvailable   = vpsPool   != null ? Math.max(0, vpsPool.getAvailableAmount())   : 0;
        return new UniversityStatsResponse(
                tokenPool != null ? tokenPool.getTotalAmount()    : 0,
                tokenPool != null ? tokenPool.getAllocatedAmount() : 0,
                tokenPoolAvailable,
                tokensTotalConsumed,
                vpsPool != null ? vpsPool.getTotalAmount()    : 0,
                vpsPool != null ? vpsPool.getAllocatedAmount() : 0,
                vpsPoolAvailable,
                vpsTotalDistributed,
                allCourses.size(), (int) activeCourses,
                (int) totalStudents, (int) totalEnrollments,
                courseStats
        );
    }
    // ── Mappers ───────────────────────────────────────────────────────────────
    private AuditLogResponse toAuditLogResponse(AuditLog l) {
        return new AuditLogResponse(
                l.getId(),
                l.getUser() != null ? l.getUser().getId() : null,
                l.getUserEmail(), l.getUserRole(),
                l.getAction(), l.getDescription(),
                l.getEntityType(), l.getEntityId(),
                l.getCreatedAt()
        );
    }
    private TokenConsumptionResponse toConsumptionResponse(TokenConsumptionLog l) {
        return new TokenConsumptionResponse(l.getId(), l.getActivityType().getId(),
                l.getActivityType().getName(), l.getQuantity(), l.getTokensConsumed(), l.getCreatedAt());
    }
}
