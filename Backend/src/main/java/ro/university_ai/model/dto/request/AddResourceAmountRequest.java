package ro.university_ai.model.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddResourceAmountRequest(
        @NotNull @Min(1) Long amount
) {}

