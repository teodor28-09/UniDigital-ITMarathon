package ro.university_ai.service;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.university_ai.exception.BusinessException;
import ro.university_ai.exception.ErrorCode;
import ro.university_ai.model.dto.request.*;
import ro.university_ai.model.dto.response.*;
import ro.university_ai.model.entity.*;
import ro.university_ai.model.enums.*;
import ro.university_ai.repository.*;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class AdminService {
    private final UserRepository                   userRepository;
    private final PasswordEncoder                  passwordEncoder;
    private final ActivityTypeRepository           activityTypeRepository;
    private final ResourcePoolRepository           resourcePoolRepository;
    private final CourseRepository                 courseRepository;
    private final ResourceRequestRepository        requestRepository;
    private final StudentResourceBalanceRepository balanceRepository;
    private final EmailService                     emailService;
    private final ProfessorService                 professorService;
    private final AuditService                     auditService;
    // ── Users ─────────────────────────────────────────────────────────────────
    public UserResponse createUser(CreateUserRequest req) {
        if (req.role() == Role.ADMIN || req.role() == Role.STUDENT)
            throw new BusinessException(ErrorCode.INVALID_ROLE);
        if (userRepository.existsByEmail(req.email()))
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS, req.email());
        String rawPassword = generatePassword();
        User user = User.builder()
                .email(req.email())
                .password(passwordEncoder.encode(rawPassword))
                .firstName(req.firstName())
                .lastName(req.lastName())
                .role(req.role())
                .isActive(true)
                .build();
        userRepository.save(user);
        if (req.role() == Role.PROFESSOR)
            emailService.sendWelcomeProfessorEmail(user.getEmail(), user.getFirstName(), rawPassword);
        else
            emailService.sendWelcomeAuditEmail(user.getEmail(), user.getFirstName(), rawPassword);
        auditService.log(user, AuditAction.USER_CREATED,
                "Admin created account for " + user.getRole() + ": " + user.getEmail(), "User", user.getId().toString());
        return toUserResponse(user);
    }
    public void deactivateUser(UUID userId) {
        User user = findUser(userId);
        if (user.getRole() == Role.ADMIN)
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_ADMIN);
        user.setActive(false);
        userRepository.save(user);
        auditService.log(user, AuditAction.USER_DEACTIVATED,
                "User deactivated: " + user.getEmail(), "User", user.getId().toString());
    }
    public void reactivateUser(UUID userId) {
        User user = findUser(userId);
        if (user.getRole() == Role.ADMIN)
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_ADMIN);
        user.setActive(true);
        userRepository.save(user);
        auditService.log(user, AuditAction.USER_REACTIVATED,
                "User reactivated: " + user.getEmail(), "User", user.getId().toString());
    }
    public UserResponse updateRole(UUID userId, UpdateRoleRequest req) {
        if (req.role() == Role.ADMIN)
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_ADMIN);
        User user = findUser(userId);
        if (user.getRole() == Role.ADMIN)
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_ADMIN);
        Role oldRole = user.getRole();
        user.setRole(req.role());
        userRepository.save(user);
        auditService.log(user, AuditAction.USER_ROLE_CHANGED,
                "Role changed for " + user.getEmail() + ": " + oldRole + " -> " + req.role(), "User", user.getId().toString());
        return toUserResponse(user);
    }
    public List<UserResponse> getAllUsers() {
        return userRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .filter(u -> u.getRole() != Role.ADMIN)
                .map(this::toUserResponse)
                .toList();
    }
    // ── Activity types ────────────────────────────────────────────────────────
    @Transactional
    public ActivityTypeResponse createActivityType(ActivityTypeRequest req) {
        if (activityTypeRepository.existsByName(req.name()))
            throw new BusinessException(ErrorCode.ACTIVITY_TYPE_ALREADY_EXISTS, req.name());
        ActivityType at = ActivityType.builder()
                .name(req.name())
                .tokensRequired(req.tokensRequired())
                .isActive(true)
                .build();
        ActivityTypeResponse resp = toActivityTypeResponse(activityTypeRepository.save(at));
        auditService.log(null, AuditAction.ACTIVITY_TYPE_CREATED,
                "Activity type created: " + req.name() + " (" + req.tokensRequired() + " tokens)", "ActivityType", resp.id().toString());
        return resp;
    }
    public List<ActivityTypeResponse> getAllActivityTypes() {
        return activityTypeRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toActivityTypeResponse)
                .toList();
    }
    @Transactional
    public ActivityTypeResponse updateActivityType(UUID id, ActivityTypeRequest req) {
        ActivityType at = activityTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACTIVITY_TYPE_NOT_FOUND, id.toString()));
        if (!at.getName().equals(req.name()) && activityTypeRepository.existsByName(req.name()))
            throw new BusinessException(ErrorCode.ACTIVITY_TYPE_ALREADY_EXISTS, req.name());
        at.setName(req.name());
        at.setTokensRequired(req.tokensRequired());
        ActivityTypeResponse resp = toActivityTypeResponse(activityTypeRepository.save(at));
        auditService.log(null, AuditAction.ACTIVITY_TYPE_UPDATED,
                "Activity type updated: " + req.name(), "ActivityType", id.toString());
        return resp;
    }
    @Transactional
    public void deleteActivityType(UUID id) {
        ActivityType at = activityTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACTIVITY_TYPE_NOT_FOUND, id.toString()));
        at.setActive(false);
        activityTypeRepository.save(at);
        auditService.log(null, AuditAction.ACTIVITY_TYPE_DELETED,
                "Activity type deactivated: " + at.getName(), "ActivityType", id.toString());
    }
    // ── Resource pool ─────────────────────────────────────────────────────────
    @Transactional
    public ResourcePoolResponse addToTotal(ResourceType type, AddResourceAmountRequest req) {
        ResourcePool pool = resourcePoolRepository.findByType(type)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_POOL_NOT_FOUND, type.name()));
        pool.setTotalAmount(pool.getTotalAmount() + req.amount());
        ResourcePoolResponse resp = toResourcePoolResponse(resourcePoolRepository.save(pool));
        auditService.log(null, AuditAction.RESOURCE_POOL_UPDATED,
                "Added " + req.amount() + " to " + type + " pool. New total: " + pool.getTotalAmount(), "ResourcePool", pool.getId().toString());
        return resp;
    }
    public List<ResourcePoolResponse> getResourcePools() {
        return resourcePoolRepository.findAll()
                .stream()
                .map(this::toResourcePoolResponse)
                .toList();
    }
    // ── Courses ───────────────────────────────────────────────────────────────
    public List<CourseResponse> getAllCourses(CourseStatus status) {
        List<Course> courses = status != null
                ? courseRepository.findAllByStatusOrderByCreatedAtDesc(status)
                : courseRepository.findAllByOrderByCreatedAtDesc();
        return courses.stream().map(this::toCourseResponse).toList();
    }
    @Transactional
    public CourseResponse allocateCourseResources(UUID courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, courseId.toString()));
        if (course.getStatus() != CourseStatus.PENDING_RESOURCES)
            throw new BusinessException(ErrorCode.COURSE_ALREADY_ALLOCATED);
        long totalTokensNeeded = course.getTokensPerStudent() * course.getMaxStudents();
        long extraTokens       = (long) Math.ceil(totalTokensNeeded * 0.10);
        long totalTokens       = totalTokensNeeded + extraTokens;
        long totalVpsNeeded = course.getVpsPerStudent() * course.getMaxStudents();
        long extraVps       = (long) Math.ceil(totalVpsNeeded * 0.10);
        long totalVps       = totalVpsNeeded + extraVps;
        if (totalTokens > 0) {
            ResourcePool tokenPool = resourcePoolRepository.findByType(ResourceType.TOKEN)
                    .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_POOL_NOT_FOUND, "TOKEN"));
            if (tokenPool.getAvailableAmount() < totalTokens)
                throw new BusinessException(ErrorCode.INSUFFICIENT_POOL_RESOURCES, "TOKEN");
            tokenPool.setAllocatedAmount(tokenPool.getAllocatedAmount() + totalTokens);
            resourcePoolRepository.save(tokenPool);
        }
        if (totalVps > 0) {
            ResourcePool vpsPool = resourcePoolRepository.findByType(ResourceType.VPS)
                    .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_POOL_NOT_FOUND, "VPS"));
            if (vpsPool.getAvailableAmount() < totalVps)
                throw new BusinessException(ErrorCode.INSUFFICIENT_POOL_RESOURCES, "VPS");
            vpsPool.setAllocatedAmount(vpsPool.getAllocatedAmount() + totalVps);
            resourcePoolRepository.save(vpsPool);
        }
        course.setProfessorExtraTokens(extraTokens);
        course.setProfessorExtraVps(extraVps);
        course.setStatus(CourseStatus.ACTIVE);
        CourseResponse resp = toCourseResponse(courseRepository.save(course));
        auditService.log(null, AuditAction.COURSE_RESOURCES_ALLOCATED,
                "Resources allocated for course: " + course.getName() + " (tokens=" + totalTokens + ", vps=" + totalVps + ")", "Course", courseId.toString());
        return resp;
    }
    // ── Forwarded resource requests ───────────────────────────────────────────
    public List<ResourceRequestResponse> getForwardedRequests() {
        return requestRepository.findAllByStatusOrderByCreatedAtDesc(RequestStatus.FORWARDED_TO_ADMIN)
                .stream().map(this::toRequestResponse).toList();
    }
    @Transactional
    public ResourceRequestResponse resolveForwardedRequest(UUID requestId, boolean approve, AdminReviewRequest req) {
        ResourceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_REQUEST_NOT_FOUND, requestId.toString()));
        if (request.getStatus() != RequestStatus.FORWARDED_TO_ADMIN)
            throw new BusinessException(ErrorCode.RESOURCE_REQUEST_NOT_PENDING);
        request.setStatus(approve ? RequestStatus.ADMIN_APPROVED : RequestStatus.ADMIN_REJECTED);
        request.setAdminNote(req != null ? req.note() : null);
        if (approve) professorService.creditBalance(request);
        AuditAction action = approve ? AuditAction.RESOURCE_REQUEST_ADMIN_APPROVED : AuditAction.RESOURCE_REQUEST_ADMIN_REJECTED;
        auditService.log(request.getStudent(), action,
                (approve ? "Admin approved" : "Admin rejected") + " resource request for student: "
                + request.getStudent().getEmail() + ", amount: " + request.getAmountRequested() + " " + request.getResourceType(),
                "ResourceRequest", requestId.toString());
        return toRequestResponse(requestRepository.save(request));
    }
    // ── Helpers ───────────────────────────────────────────────────────────────
    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, userId.toString()));
    }
    private String generatePassword() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }
    private UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(),
                user.getFirstName(), user.getLastName(),
                user.getRole(), user.isActive());
    }
    private ActivityTypeResponse toActivityTypeResponse(ActivityType at) {
        return new ActivityTypeResponse(at.getId(), at.getName(), at.getTokensRequired(), at.isActive());
    }
    private ResourcePoolResponse toResourcePoolResponse(ResourcePool p) {
        return new ResourcePoolResponse(p.getId(), p.getType(),
                p.getTotalAmount(), p.getAllocatedAmount(), p.getAvailableAmount());
    }
    private CourseResponse toCourseResponse(Course c) {
        return new CourseResponse(
                c.getId(), c.getName(), c.getDescription(),
                c.getProfessor().getId(),
                c.getProfessor().getFirstName() + " " + c.getProfessor().getLastName(),
                c.getMaxStudents(), c.getTokensPerStudent(), c.getVpsPerStudent(),
                c.getProfessorExtraTokens(), c.getProfessorExtraVps(),
                c.getStatus(), c.getCreatedAt()
        );
    }
    private ResourceRequestResponse toRequestResponse(ResourceRequest r) {
        return new ResourceRequestResponse(
                r.getId(),
                r.getCourse().getId(), r.getCourse().getName(),
                r.getStudent().getId(),
                r.getStudent().getFirstName() + " " + r.getStudent().getLastName(),
                r.getResourceType(), r.getAmountRequested(),
                r.getStatus(), r.getProfessorNote(), r.getAdminNote(),
                r.getCreatedAt(), r.getUpdatedAt()
        );
    }
}
