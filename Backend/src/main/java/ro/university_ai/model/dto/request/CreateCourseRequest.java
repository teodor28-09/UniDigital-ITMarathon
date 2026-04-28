package ro.university_ai.model.dto.request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record CreateCourseRequest(
        @NotBlank String name,
        String description,
        @NotNull @Min(1) Integer maxStudents,
        @NotNull @Min(0) Long tokensPerStudent,
        @NotNull @Min(0) Long vpsPerStudent
) {}
