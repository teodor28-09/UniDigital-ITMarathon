package ro.university_ai.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ro.university_ai.model.enums.Role;

// Admin creaza profesor sau audit
// Parola NU vine din request — e generata in service
public record CreateUserRequest(
        @NotBlank @Email String email,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull Role role  // accepta doar PROFESSOR sau AUDIT, validat in service
) {}