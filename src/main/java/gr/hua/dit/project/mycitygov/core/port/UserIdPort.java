package gr.hua.dit.project.mycitygov.core.port;

import gr.hua.dit.project.mycitygov.core.port.dto.UserIdValidationResult;

/**
 * Port to external service for Gov User ID validation (Mock Gov Login).
 */
public interface UserIdPort {

    /**
     * Validates an ID number (e.g., AFM/AMKA) and returns basic user info.
     * @param idNumber The ID number to validate.
     * @return Result containing basic validated info.
     */
    UserIdValidationResult validateUserId(final String idNumber);
}