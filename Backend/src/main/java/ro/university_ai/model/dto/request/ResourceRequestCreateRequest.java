package ro.university_ai.model.dto.request;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import ro.university_ai.model.enums.ResourceType;
public record ResourceRequestCreateRequest(
        @NotNull ResourceType resourceType,
        @NotNull @Min(1) Long amountRequested
) {}
