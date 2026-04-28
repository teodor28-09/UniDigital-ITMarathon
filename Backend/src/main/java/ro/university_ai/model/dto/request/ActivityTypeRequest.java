package ro.university_ai.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ActivityTypeRequest(
        @NotBlank String name,
        @NotNull @Min(1) Integer tokensRequired
) {}

