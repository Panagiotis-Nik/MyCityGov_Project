package gr.hua.dit.project.mycitygov.core.port.dto;

/**
 * UserValidationResult DTO.
 * Represents the response from the external Gov ID validation service.
 */
public record UserIdValidationResult(
        String idNumber,
        boolean exists,
        String firstName,
        String lastName
) {}