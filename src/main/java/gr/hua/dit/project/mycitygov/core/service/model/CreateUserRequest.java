package gr.hua.dit.project.mycitygov.core.service.model;

import gr.hua.dit.project.mycitygov.core.model.UserType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for requesting the creation (registration) of a User.
 */
public record CreateUserRequest(
        @NotNull UserType type,
        @NotNull @NotBlank @Size(max = 20) String idNumber, // e.g., AFM/AMKA
        @NotNull @NotBlank @Size(max = 100) String firstName,
        @NotNull @NotBlank @Size(max = 100) String lastName,
        @NotNull @NotBlank @Size(max = 100) @Email String emailAddress,
        @NotNull @NotBlank @Size(min = 4, max = 24) String rawPassword
) {}