package ro.university_ai.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.university_ai.model.dto.request.AddResourceAmountRequest;
import ro.university_ai.model.dto.request.ActivityTypeRequest;
import ro.university_ai.model.dto.request.AdminReviewRequest;
import ro.university_ai.model.dto.request.CreateUserRequest;
import ro.university_ai.model.dto.request.UpdateRoleRequest;
import ro.university_ai.model.enums.ResourceType;
import ro.university_ai.model.dto.response.ActivityTypeResponse;
import ro.university_ai.model.dto.response.CourseResponse;
import ro.university_ai.model.dto.response.ResourcePoolResponse;
import ro.university_ai.model.dto.response.ResourceRequestResponse;
import ro.university_ai.model.dto.response.UserResponse;
import ro.university_ai.model.enums.CourseStatus;
import ro.university_ai.service.AdminService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest req) {
        return adminService.createUser(req);
    }

    @GetMapping("/users")
    public List<UserResponse> getAllUsers() {
        return adminService.getAllUsers();
    }

    @PatchMapping("/users/{userId}/role")
    public UserResponse updateRole(@PathVariable UUID userId, @Valid @RequestBody UpdateRoleRequest req) {
        return adminService.updateRole(userId, req);
    }

    @PatchMapping("/users/{userId}/deactivate")
    public void deactivate(@PathVariable UUID userId) {
        adminService.deactivateUser(userId);
    }

    @PatchMapping("/users/{userId}/reactivate")
    public void reactivate(@PathVariable UUID userId) {
        adminService.reactivateUser(userId);
    }

    // ── Activity types ────────────────────────────────────────────────────────

    @PostMapping("/activity-types")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityTypeResponse createActivityType(@Valid @RequestBody ActivityTypeRequest req) {
        return adminService.createActivityType(req);
    }

    @GetMapping("/activity-types")
    public List<ActivityTypeResponse> getAllActivityTypes() {
        return adminService.getAllActivityTypes();
    }

    @PutMapping("/activity-types/{id}")
    public ActivityTypeResponse updateActivityType(@PathVariable UUID id,
                                                   @Valid @RequestBody ActivityTypeRequest req) {
        return adminService.updateActivityType(id, req);
    }

    @DeleteMapping("/activity-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivityType(@PathVariable UUID id) {
        adminService.deleteActivityType(id);
    }

    // ── Resource pool ─────────────────────────────────────────────────────────

    @GetMapping("/resources")
    public List<ResourcePoolResponse> getResourcePools() {
        return adminService.getResourcePools();
    }

    @PatchMapping("/resources/{type}")
    public ResourcePoolResponse addToTotal(@PathVariable ResourceType type,
                                           @Valid @RequestBody AddResourceAmountRequest req) {
        return adminService.addToTotal(type, req);
    }

    // ── Courses ───────────────────────────────────────────────────────────────

    @GetMapping("/courses")
    public List<CourseResponse> getAllCourses(@RequestParam(required = false) CourseStatus status) {
        return adminService.getAllCourses(status);
    }

    @PostMapping("/courses/{courseId}/allocate")
    public CourseResponse allocateCourseResources(@PathVariable UUID courseId) {
        return adminService.allocateCourseResources(courseId);
    }

    // ── Forwarded resource requests ───────────────────────────────────────────

    @GetMapping("/resource-requests/forwarded")
    public List<ResourceRequestResponse> getForwardedRequests() {
        return adminService.getForwardedRequests();
    }

    @PatchMapping("/resource-requests/{requestId}/approve")
    public ResourceRequestResponse approveForwardedRequest(@PathVariable UUID requestId,
                                                           @RequestBody(required = false) AdminReviewRequest req) {
        return adminService.resolveForwardedRequest(requestId, true, req);
    }

    @PatchMapping("/resource-requests/{requestId}/reject")
    public ResourceRequestResponse rejectForwardedRequest(@PathVariable UUID requestId,
                                                          @RequestBody(required = false) AdminReviewRequest req) {
        return adminService.resolveForwardedRequest(requestId, false, req);
    }
}
