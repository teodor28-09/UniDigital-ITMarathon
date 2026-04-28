package ro.university_ai.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ro.university_ai.model.dto.request.ConsumeTokensRequest;
import ro.university_ai.model.dto.request.ResourceRequestCreateRequest;
import ro.university_ai.model.dto.response.*;
import ro.university_ai.service.AdminService;
import ro.university_ai.service.StudentService;
import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;
    private final AdminService   adminService;

    @GetMapping("/activity-types")
    public List<ActivityTypeResponse> getActivityTypes() {
        return adminService.getAllActivityTypes().stream()
                .filter(ActivityTypeResponse::isActive)
                .toList();
    }

    @GetMapping("/courses")
    public List<CourseWithEnrollmentResponse> getAvailableCourses() {
        return studentService.getAvailableCourses();
    }

    @GetMapping("/courses/enrolled")
    public List<EnrollmentResponse> getMyEnrollments() {
        return studentService.getMyEnrollments();
    }

    @PostMapping("/courses/{courseId}/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(@PathVariable UUID courseId) {
        return studentService.enroll(courseId);
    }

    @GetMapping("/courses/{courseId}/materials")
    public List<CourseMaterialResponse> getMaterials(@PathVariable UUID courseId) {
        return studentService.getMaterials(courseId);
    }
    @GetMapping("/courses/{courseId}/materials/{materialId}/download")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable UUID courseId,
                                                     @PathVariable UUID materialId) {
        return studentService.downloadMaterial(courseId, materialId);
    }

    @GetMapping("/courses/{courseId}/balance")
    public StudentResourceBalanceResponse getMyBalance(@PathVariable UUID courseId) {
        return studentService.getMyBalance(courseId);
    }

    @PostMapping("/courses/{courseId}/consume-tokens")
    @ResponseStatus(HttpStatus.CREATED)
    public List<TokenConsumptionResponse> consumeTokens(@PathVariable UUID courseId,
                                                        @Valid @RequestBody ConsumeTokensRequest req) {
        return studentService.consumeTokens(courseId, req);
    }

    @GetMapping("/courses/{courseId}/consume-tokens")
    public List<TokenConsumptionResponse> getConsumptionHistory(@PathVariable UUID courseId) {
        return studentService.getMyConsumptionHistory(courseId);
    }

    @PostMapping(value = "/courses/{courseId}/submissions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SubmissionResponse submitHomework(@PathVariable UUID courseId,
                                             @RequestParam("file") MultipartFile file) {
        return studentService.submitHomework(courseId, file);
    }
    @GetMapping("/courses/{courseId}/submissions")
    public List<SubmissionResponse> getMySubmissions(@PathVariable UUID courseId) {
        return studentService.getMySubmissions(courseId);
    }

    @PostMapping("/courses/{courseId}/resource-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceRequestResponse requestExtraResources(@PathVariable UUID courseId,
                                                         @Valid @RequestBody ResourceRequestCreateRequest req) {
        return studentService.requestExtraResources(courseId, req);
    }
    @GetMapping("/courses/{courseId}/resource-requests")
    public List<ResourceRequestResponse> getMyRequests(@PathVariable UUID courseId) {
        return studentService.getMyRequests(courseId);
    }
}
