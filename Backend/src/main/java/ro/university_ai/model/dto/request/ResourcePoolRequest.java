package ro.university_ai.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import ro.university_ai.model.enums.ResourceType;

public record ResourcePoolRequest(
        @NotNull ResourceType type,
        @NotNull @Min(0) Long totalAmount
) {}

