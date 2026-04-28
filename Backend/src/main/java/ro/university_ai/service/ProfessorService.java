package ro.university_ai.service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ro.university_ai.config.AppProperties;
import ro.university_ai.exception.BusinessException;
import ro.university_ai.exception.ErrorCode;
import ro.university_ai.model.dto.request.CreateCourseRequest;
import ro.university_ai.model.dto.request.ReviewResourceRequestRequest;
import ro.university_ai.model.dto.response.CourseMaterialResponse;
import ro.university_ai.model.dto.response.CourseResponse;
import ro.university_ai.model.dto.response.ResourceRequestResponse;
import ro.university_ai.model.entity.Course;
import ro.university_ai.model.entity.CourseMaterial;
import ro.university_ai.model.entity.ResourceRequest;
import ro.university_ai.model.entity.StudentResourceBalance;
import ro.university_ai.model.entity.User;
import ro.university_ai.model.enums.RequestStatus;
import ro.university_ai.model.enums.ResourceType;
import ro.university_ai.model.enums.AuditAction;
import ro.university_ai.repository.CourseMaterialRepository;
import ro.university_ai.repository.CourseRepository;
import ro.university_ai.repository.ResourceRequestRepository;
import ro.university_ai.repository.StudentResourceBalanceRepository;
import ro.university_ai.repository.UserRepository;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
@Slf4j
public class ProfessorService {
    private final CourseRepository                  courseRepository;
    private final CourseMaterialRepository          materialRepository;
    private final ResourceRequestRepository         requestRepository;
    private final StudentResourceBalanceRepository  balanceRepository;
    private final UserRepository                    userRepository;
    private final AppProperties                     appProperties;
    private final AuditService                      auditService;

    @Transactional
    public CourseResponse createCourse(CreateCourseRequest req) {
        User professor = currentUser();
        Course course = Course.builder()
                .name(req.name())
                .description(req.description())
                .professor(professor)
                .maxStudents(req.maxStudents())
                .tokensPerStudent(req.tokensPerStudent())
                .vpsPerStudent(req.vpsPerStudent())
                .build();
        Course saved = courseRepository.save(course);
        auditService.log(professor, AuditAction.COURSE_CREATED,
                "Professor created course: " + saved.getName(), "Course", saved.getId().toString());
        return toCourseResponse(saved);
    }
    public List<CourseResponse> getMyCourses() {
        User professor = currentUser();
        return courseRepository.findAllByProfessorOrderByCreatedAtDesc(professor)
                .stream()
                .map(this::toCourseResponse)
                .toList();
    }
    public CourseResponse getCourse(UUID courseId) {
        Course course = findCourse(courseId);
        assertOwns(course);
        return toCourseResponse(course);
    }

    @Transactional
    public CourseMaterialResponse uploadMaterial(UUID courseId, MultipartFile file) {
        Course course = findCourse(courseId);
        assertOwns(course);
        String storedFilename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path uploadPath = Paths.get(appProperties.getUploadDir(), courseId.toString());
        try {
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(), uploadPath.resolve(storedFilename));
        } catch (IOException e) {
            log.error("Failed to store file for course={}", courseId, e);
            throw new BusinessException(ErrorCode.FILE_UPLOAD_FAILED);
        }
        CourseMaterial material = CourseMaterial.builder()
                .course(course)
                .originalFilename(file.getOriginalFilename())
                .storedFilename(storedFilename)
                .contentType(file.getContentType())
                .size(file.getSize())
                .build();
        CourseMaterial saved = materialRepository.save(material);
        auditService.log(currentUser(), AuditAction.MATERIAL_UPLOADED,
                "Professor uploaded material: " + file.getOriginalFilename() + " to course: " + course.getName(),
                "CourseMaterial", saved.getId().toString());
        return toMaterialResponse(saved);
    }
    public List<CourseMaterialResponse> getMaterials(UUID courseId) {
        Course course = findCourse(courseId);
        assertOwns(course);
        return materialRepository.findAllByCourseOrderByCreatedAtDesc(course)
                .stream()
                .map(this::toMaterialResponse)
                .toList();
    }

    public Resource downloadMaterial(UUID courseId, UUID materialId) {
        Course course = findCourse(courseId);
        assertOwns(course);

        CourseMaterial material = materialRepository.findById(materialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MATERIAL_NOT_FOUND, materialId.toString()));

        Path filePath = Paths.get(appProperties.getUploadDir(), courseId.toString(), material.getStoredFilename());

        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable())
                throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
            return resource;
        } catch (MalformedURLException e) {
            throw new BusinessException(ErrorCode.FILE_NOT_FOUND);
        }
    }

    public CourseMaterial getMaterialEntity(UUID courseId, UUID materialId) {
        findCourse(courseId);
        return materialRepository.findById(materialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MATERIAL_NOT_FOUND, materialId.toString()));
    }

    @Transactional
    public void deleteMaterial(UUID courseId, UUID materialId) {
        Course course = findCourse(courseId);
        assertOwns(course);

        CourseMaterial material = materialRepository.findById(materialId)
                .orElseThrow(() -> new BusinessException(ErrorCode.MATERIAL_NOT_FOUND, materialId.toString()));

        Path filePath = Paths.get(appProperties.getUploadDir(), courseId.toString(), material.getStoredFilename());
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.warn("Could not delete file from disk: {}", filePath, e);
        }

        materialRepository.delete(material);
        auditService.log(currentUser(), AuditAction.MATERIAL_DELETED,
                "Professor deleted material: " + material.getOriginalFilename() + " from course id: " + courseId,
                "CourseMaterial", materialId.toString());
    }

    public List<ResourceRequestResponse> getPendingRequests(UUID courseId) {
        Course course = findCourse(courseId);
        assertOwns(course);
        return requestRepository.findAllByCourseOrderByCreatedAtDesc(course)
                .stream()
                .filter(r -> r.getStatus() == RequestStatus.PENDING)
                .map(this::toRequestResponse)
                .toList();
    }

    public List<ResourceRequestResponse> getAllRequests(UUID courseId) {
        Course course = findCourse(courseId);
        assertOwns(course);
        return requestRepository.findAllByCourseOrderByCreatedAtDesc(course)
                .stream()
                .map(this::toRequestResponse)
                .toList();
    }
    @Transactional
    public ResourceRequestResponse approveRequest(UUID requestId, ReviewResourceRequestRequest req) {
        ResourceRequest request = findRequest(requestId);
        assertOwns(request.getCourse());
        assertPending(request);

        long alreadyApproved = requestRepository.sumAmountByCourseAndTypeAndStatus(
                request.getCourse(), request.getResourceType(), RequestStatus.APPROVED);
        long buffer = request.getResourceType() == ResourceType.TOKEN
                ? request.getCourse().getProfessorExtraTokens()
                : request.getCourse().getProfessorExtraVps();
        long remaining = buffer - alreadyApproved;

        if (request.getAmountRequested() > remaining)
            throw new BusinessException(ErrorCode.EXCEEDS_PROFESSOR_BUFFER);

        request.setStatus(RequestStatus.APPROVED);
        request.setProfessorNote(req != null ? req.note() : null);
        creditBalance(request);
        ResourceRequestResponse resp = toRequestResponse(requestRepository.save(request));
        auditService.log(currentUser(), AuditAction.RESOURCE_REQUEST_APPROVED,
                "Professor approved resource request for student: " + request.getStudent().getEmail()
                + ", amount: " + request.getAmountRequested() + " " + request.getResourceType(),
                "ResourceRequest", requestId.toString());
        return resp;
    }

    @Transactional
    public ResourceRequestResponse forwardToAdmin(UUID requestId, ReviewResourceRequestRequest req) {
        ResourceRequest request = findRequest(requestId);
        assertOwns(request.getCourse());
        assertPending(request);

        request.setStatus(RequestStatus.FORWARDED_TO_ADMIN);
        request.setProfessorNote(req != null ? req.note() : null);
        ResourceRequestResponse resp = toRequestResponse(requestRepository.save(request));
        auditService.log(currentUser(), AuditAction.RESOURCE_REQUEST_FORWARDED_TO_ADMIN,
                "Professor forwarded resource request to admin for student: " + request.getStudent().getEmail()
                + ", amount: " + request.getAmountRequested() + " " + request.getResourceType(),
                "ResourceRequest", requestId.toString());
        return resp;
    }

    @Transactional
    public ResourceRequestResponse rejectRequest(UUID requestId, ReviewResourceRequestRequest req) {
        ResourceRequest request = findRequest(requestId);
        assertOwns(request.getCourse());
        assertPending(request);
        request.setStatus(RequestStatus.REJECTED);
        request.setProfessorNote(req != null ? req.note() : null);
        ResourceRequestResponse resp = toRequestResponse(requestRepository.save(request));
        auditService.log(currentUser(), AuditAction.RESOURCE_REQUEST_REJECTED,
                "Professor rejected resource request for student: " + request.getStudent().getEmail()
                + ", amount: " + request.getAmountRequested() + " " + request.getResourceType(),
                "ResourceRequest", requestId.toString());
        return resp;
    }


    private User currentUser() {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, userId));
    }
    private Course findCourse(UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COURSE_NOT_FOUND, courseId.toString()));
    }
    private ResourceRequest findRequest(UUID requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_REQUEST_NOT_FOUND, requestId.toString()));
    }
    private void assertOwns(Course course) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!course.getProfessor().getId().toString().equals(userId))
            throw new BusinessException(ErrorCode.COURSE_NOT_OWNED);
    }
    private void assertPending(ResourceRequest request) {
        if (request.getStatus() != RequestStatus.PENDING)
            throw new BusinessException(ErrorCode.RESOURCE_REQUEST_NOT_PENDING);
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
    private CourseMaterialResponse toMaterialResponse(CourseMaterial m) {
        return new CourseMaterialResponse(
                m.getId(), m.getCourse().getId(),
                m.getOriginalFilename(), m.getContentType(),
                m.getSize(), m.getCreatedAt()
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

    void creditBalance(ResourceRequest request) {
        StudentResourceBalance balance = balanceRepository
                .findByStudentAndCourse(request.getStudent(), request.getCourse())
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_ENROLLED));

        if (request.getResourceType() == ResourceType.TOKEN)
            balance.setTokenBalance(balance.getTokenBalance() + request.getAmountRequested());
        else
            balance.setVpsBalance(balance.getVpsBalance() + request.getAmountRequested());

        balanceRepository.save(balance);
    }
}
