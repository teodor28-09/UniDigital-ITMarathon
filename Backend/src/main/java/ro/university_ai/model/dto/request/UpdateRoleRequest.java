package ro.university_ai.model.dto.request;

import jakarta.validation.constraints.NotNull;
import ro.university_ai.model.enums.Role;

public record UpdateRoleRequest(
        @NotNull Role role
) {}

