package ro.university_ai.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;import ro.university_ai.model.dto.request.CreateCourseRequest;
import ro.university_ai.model.dto.request.ReviewResourceRequestRequest;
import ro.university_ai.model.dto.response.CourseMaterialResponse;
import ro.university_ai.model.dto.response.CourseResponse;
import ro.university_ai.model.dto.response.ResourceRequestResponse;
import ro.university_ai.service.ProfessorService;
import java.util.List;
import java.util.UUID;
@RestController
@RequestMapping("/api/professor")
@RequiredArgsConstructor
public class ProfessorController {
    private final ProfessorService professorService;


    @PostMapping("/courses")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseResponse createCourse(@Valid @RequestBody CreateCourseRequest req) {
        return professorService.createCourse(req);
    }

    @GetMapping("/courses")
    public List<CourseResponse> getMyCourses() {
        return professorService.getMyCourses();
    }

    @GetMapping("/courses/{courseId}")
    public CourseResponse getCourse(@PathVariable UUID courseId) {
        return professorService.getCourse(courseId);
    }

    @PostMapping(value = "/courses/{courseId}/materials", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CourseMaterialResponse uploadMaterial(@PathVariable UUID courseId,
                                                 @RequestParam("file") MultipartFile file) {
        return professorService.uploadMaterial(courseId, file);
    }

    @GetMapping("/courses/{courseId}/materials")
    public List<CourseMaterialResponse> getMaterials(@PathVariable UUID courseId) {
        return professorService.getMaterials(courseId);
    }

    @GetMapping("/courses/{courseId}/materials/{materialId}/download")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable UUID courseId,
                                                     @PathVariable UUID materialId) {
        Resource resource = professorService.downloadMaterial(courseId, materialId);
        String originalFilename = professorService.getMaterialEntity(courseId, materialId).getOriginalFilename();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + originalFilename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @DeleteMapping("/courses/{courseId}/materials/{materialId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMaterial(@PathVariable UUID courseId, @PathVariable UUID materialId) {
        professorService.deleteMaterial(courseId, materialId);
    }

    @GetMapping("/courses/{courseId}/resource-requests")
    public List<ResourceRequestResponse> getPendingRequests(@PathVariable UUID courseId) {
        return professorService.getPendingRequests(courseId);
    }

    @GetMapping("/courses/{courseId}/resource-requests/all")
    public List<ResourceRequestResponse> getAllRequests(@PathVariable UUID courseId) {
        return professorService.getAllRequests(courseId);
    }

    @PatchMapping("/resource-requests/{requestId}/approve")
    public ResourceRequestResponse approveRequest(@PathVariable UUID requestId,
                                                   @RequestBody(required = false) ReviewResourceRequestRequest req) {
        return professorService.approveRequest(requestId, req);
    }

    @PatchMapping("/resource-requests/{requestId}/reject")
    public ResourceRequestResponse rejectRequest(@PathVariable UUID requestId,
                                                  @RequestBody(required = false) ReviewResourceRequestRequest req) {
        return professorService.rejectRequest(requestId, req);
    }

    @PatchMapping("/resource-requests/{requestId}/forward")
    public ResourceRequestResponse forwardToAdmin(@PathVariable UUID requestId,
                                                   @RequestBody(required = false) ReviewResourceRequestRequest req) {
        return professorService.forwardToAdmin(requestId, req);
    }
}
