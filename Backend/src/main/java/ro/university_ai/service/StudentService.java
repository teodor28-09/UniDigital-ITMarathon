package ro.university_ai.service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ro.university_ai.config.AppProperties;
import ro.university_ai.exception.BusinessException;
import ro.university_ai.exception.ErrorCode;
import ro.university_ai.model.dto.request.ConsumeTokensRequest;
import ro.university_ai.model.dto.request.ResourceRequestCreateRequest;
import ro.university_ai.model.dto.response.*;
import ro.university_ai.model.entity.*;
import ro.university_ai.model.enums.AuditAction;
import ro.university_ai.model.enums.CourseStatus;
import ro.university_ai.model.enums.RequestStatus;
import ro.university_ai.repository.*;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
@Slf4j
public class StudentService {
    private final CourseRepository                courseRepository;
    private final EnrollmentRepository            enrollmentRepository;
    private final StudentResourceBalanceRepository balanceRepository;
    private final CourseMaterialRepository        materialRepository;
    private final SubmissionRepository            submissionRepository;
    private final TokenConsumptionLogRepository   consumptionLogRepository;
    private final ActivityTypeRepository          activityTypeRepository;
    private final ResourceRequestRepository       requestRepository;
    private final UserRepository                  userRepository;
    private final AppProperties                   appProperties;
    private final AuditService                    auditService;
    private final EmailService                    emailService;

    public List<CourseWithEnrollmentResponse> getAvailableCourses() {
        User student = currentUser();
        return courseRepository.findAllByStatusOrderByCreatedAtDesc(CourseStatus.ACTIVE)
                .stream()
                .map(c -> {
                    long count = enrollmentRepository.countByCourse(c);
                    boolean enrolled = enrollmentRepository.existsByStudentAndCourse(student, c);
                    return new CourseWithEnrollmentResponse(toCourseResponse(c), enrolled, count);
                })
                .toList();
    }
    public List<EnrollmentResponse> getMyEnrollments() {
        User student = currentUser();
        return enrollmentRepository.findAllByStudentOrderByEnrolledAtDesc(student)
                .stream()
                .map(e -> toEnrollmentResponse(e, enrollmentRepository.countByCourse(e.getCourse())))
                .toList();
    }
    @Transactional
    public EnrollmentResponse enroll(UUID courseId) {
        User student = currentUser();
        Course course = findCourse(courseId);
        if (course.getStatus() != CourseStatus.ACTIVE)
            throw new BusinessException(ErrorCode.COURSE_NOT_ACTIVE);
        if (enrollmentRepository.existsByStudentAndCourse(student, course))
            throw new BusinessException(ErrorCode.ALREADY_ENROLLED);
        long enrolled = enrollmentRepository.countByCourse(course);
        if (enrolled >= course.getMaxStudents())
            throw new BusinessException(ErrorCode.COURSE_FULL);

        Enrollment enrollment = enrollmentRepository.save(
                Enrollment.builder().student(student).course(course).build());

        balanceRepository.save(StudentResourceBalance.builder()
                .student(student).course(course)
                .tokenBalance(course.getTokensPerStudent())
                .vpsBalance(course.getVpsPerStudent())
                .build());

        auditService.log(student, AuditAction.STUDENT_ENROLLED,
                "Student enrolled in course: " + course.getName(), "Course", courseId.toString());

        if (course.getVpsPerStudent() > 0) {
            emailService.sendVpsActivatedEmail(
                    student.getEmail(),
                    student.getFirstName() + " " + student.getLastName(),
                    course.getName()
            );
        }

        return toEnrollmentResponse(enrollment, enrolled + 1);
    }
    // -- Course page -----------------------------------------------------------
    public List<CourseMaterialResponse> getMaterials(UUID courseId) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        return materialRepository.findAllByCourseOrderByCreatedAtDesc(course)
                .stream()
                .map(this::toMaterialResponse)
                .toList();
    }
    public ResponseEntity<Resource> downloadMaterial(UUID courseId, UUID materialId) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        CourseMaterial material = materialRepository.findById(materialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MATERIAL_NOT_FOUND, materialId.toString()));
        Path filePath = Paths.get(appProperties.getUploadDir(), courseId.toString(), material.getStoredFilename());
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable())
                throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + material.getOriginalFilename() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (MalformedURLException e) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }
    }
    public StudentResourceBalanceResponse getMyBalance(UUID courseId) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        StudentResourceBalance balance = balanceRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_ENROLLED));
        return new StudentResourceBalanceResponse(course.getId(), course.getName(),
                balance.getTokenBalance(), balance.getVpsBalance());
    }
    // -- Token consumption -----------------------------------------------------
    @Transactional
    public List<TokenConsumptionResponse> consumeTokens(UUID courseId, ConsumeTokensRequest req) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        StudentResourceBalance balance = balanceRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_ENROLLED));
        // compute total cost upfront
        long totalCost = 0;
        List<ActivityType> resolved = new ArrayList<>();
        for (ConsumeTokensRequest.ActivityEntry entry : req.activities()) {
            ActivityType at = activityTypeRepository.findById(entry.activityTypeId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.ACTIVITY_TYPE_NOT_FOUND, entry.activityTypeId().toString()));
            if (!at.isActive())
                throw new BusinessException(ErrorCode.ACTIVITY_TYPE_INACTIVE, at.getName());
            totalCost += (long) at.getTokensRequired() * entry.quantity();
            resolved.add(at);
        }
        if (balance.getTokenBalance() < totalCost)
            throw new BusinessException(ErrorCode.INSUFFICIENT_TOKEN_BALANCE);
        balance.setTokenBalance(balance.getTokenBalance() - totalCost);
        balanceRepository.save(balance);

        List<TokenConsumptionResponse> results = new ArrayList<>();
        List<ConsumeTokensRequest.ActivityEntry> entries = req.activities();
        for (int i = 0; i < entries.size(); i++) {
            ConsumeTokensRequest.ActivityEntry entry = entries.get(i);
            ActivityType at = resolved.get(i);
            long cost = (long) at.getTokensRequired() * entry.quantity();
            TokenConsumptionLog logEntry = TokenConsumptionLog.builder()
                    .student(student).course(course).activityType(at)
                    .quantity(entry.quantity()).tokensConsumed(cost).build();
            results.add(toConsumptionResponse(consumptionLogRepository.save(logEntry)));
        }

        auditService.log(student, AuditAction.TOKENS_CONSUMED,
                "Student consumed " + totalCost + " tokens in course: " + course.getName()
                + " (" + req.activities().size() + " activities)", "Course", courseId.toString());
        return results;
    }
    public List<TokenConsumptionResponse> getMyConsumptionHistory(UUID courseId) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        return consumptionLogRepository.findAllByStudentAndCourseOrderByCreatedAtDesc(student, course)
                .stream().map(this::toConsumptionResponse).toList();
    }
    // -- Submissions -----------------------------------------------------------
    @Transactional
    public SubmissionResponse submitHomework(UUID courseId, MultipartFile file) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        String storedFilename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get(appProperties.getUploadDir(), courseId.toString(), "submissions", student.getId().toString());
        try {
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(), uploadPath.resolve(storedFilename));
        } catch (IOException e) {
            log.error("Failed to store submission for student={} course={}", student.getId(), courseId, e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
        Submission submission = Submission.builder()
                .student(student).course(course)
                .originalFilename(file.getOriginalFilename())
                .storedFilename(storedFilename)
                .contentType(file.getContentType())
                .size(file.getSize())
                .build();
        SubmissionResponse resp = toSubmissionResponse(submissionRepository.save(submission));
        auditService.log(student, AuditAction.HOMEWORK_SUBMITTED,
                "Student submitted homework: " + file.getOriginalFilename() + " for course: " + course.getName(),
                "Submission", resp.id().toString());
        return resp;
    }
    public List<SubmissionResponse> getMySubmissions(UUID courseId) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        return submissionRepository.findAllByStudentAndCourseOrderByCreatedAtDesc(student, course)
                .stream().map(this::toSubmissionResponse).toList();
    }
    // -- Resource requests -----------------------------------------------------
    @Transactional
    public ResourceRequestResponse requestExtraResources(UUID courseId, ResourceRequestCreateRequest req) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        ResourceRequest request = ResourceRequest.builder()
                .course(course).student(student)
                .resourceType(req.resourceType())
                .amountRequested(req.amountRequested())
                .status(RequestStatus.PENDING)
                .build();
        ResourceRequestResponse resp = toRequestResponse(requestRepository.save(request));
        auditService.log(student, AuditAction.RESOURCE_REQUEST_CREATED,
                "Student requested " + req.amountRequested() + " extra " + req.resourceType()
                + " for course: " + course.getName(), "ResourceRequest", resp.id().toString());
        return resp;
    }
    public List<ResourceRequestResponse> getMyRequests(UUID courseId) {
        User student = currentUser();
        Course course = findCourse(courseId);
        assertEnrolled(student, course);
        return requestRepository.findAllByCourseOrderByCreatedAtDesc(course)
                .stream()
                .filter(r -> r.getStudent().getId().equals(student.getId()))
                .map(this::toRequestResponse)
                .toList();
    }
    // -- Helpers ---------------------------------------------------------------
    private User currentUser() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, userId));
    }
    private Course findCourse(UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, courseId.toString()));
    }
    private void assertEnrolled(User student, Course course) {
        if (!enrollmentRepository.existsByStudentAndCourse(student, course))
            throw new BusinessException(ErrorCode.NOT_ENROLLED);
    }
    private CourseResponse toCourseResponse(Course c) {
        return new CourseResponse(c.getId(), c.getName(), c.getDescription(),
                c.getProfessor().getId(),
                c.getProfessor().getFirstName() + " " + c.getProfessor().getLastName(),
                c.getMaxStudents(), c.getTokensPerStudent(), c.getVpsPerStudent(),
                c.getProfessorExtraTokens(), c.getProfessorExtraVps(),
                c.getStatus(), c.getCreatedAt());
    }
    private EnrollmentResponse toEnrollmentResponse(Enrollment e, long enrolledCount) {
        return new EnrollmentResponse(e.getCourse().getId(), e.getCourse().getName(),
                e.getCourse().getProfessor().getFirstName() + " " + e.getCourse().getProfessor().getLastName(),
                e.getCourse().getMaxStudents(), enrolledCount, e.getEnrolledAt());
    }
    private CourseMaterialResponse toMaterialResponse(CourseMaterial m) {
        return new CourseMaterialResponse(m.getId(), m.getCourse().getId(),
                m.getOriginalFilename(), m.getContentType(), m.getSize(), m.getCreatedAt());
    }
    private SubmissionResponse toSubmissionResponse(Submission s) {
        return new SubmissionResponse(s.getId(), s.getCourse().getId(),
                s.getOriginalFilename(), s.getContentType(), s.getSize(), s.getCreatedAt());
    }
    private TokenConsumptionResponse toConsumptionResponse(TokenConsumptionLog l) {
        return new TokenConsumptionResponse(l.getId(), l.getActivityType().getId(),
                l.getActivityType().getName(), l.getQuantity(), l.getTokensConsumed(), l.getCreatedAt());
    }
    private ResourceRequestResponse toRequestResponse(ResourceRequest r) {
        return new ResourceRequestResponse(r.getId(),
                r.getCourse().getId(), r.getCourse().getName(),
                r.getStudent().getId(),
                r.getStudent().getFirstName() + " " + r.getStudent().getLastName(),
                r.getResourceType(), r.getAmountRequested(),
                r.getStatus(), r.getProfessorNote(), r.getAdminNote(),
                r.getCreatedAt(), r.getUpdatedAt());
    }
}
