package gr.hua.dit.project.mycitygov.core.service.model;

import gr.hua.dit.project.mycitygov.core.model.RequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for updating the status of a request (used by Employees/Admins).
 */
public record UpdateRequestStatusRequest(
        @NotNull RequestStatus newStatus,
        @Size(max = 2000) String comments
) {}