package ro.university_ai.model.dto.response;

import ro.university_ai.model.enums.Role;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        Role role,
        boolean isActive
) {}
