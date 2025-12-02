package gr.hua.dit.project.mycitygov.core.service.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO for opening a new Request by a Citizen.
 */
public record OpenRequestRequest(
        @NotNull @Positive Long departmentId,
        @NotNull @NotBlank @Size(max = 255) String subject,
        @NotNull @NotBlank @Size(max = 2000) String content,
        @Size(max = 255) String attachmentUrl
) {}