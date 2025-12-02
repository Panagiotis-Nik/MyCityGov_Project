package gr.hua.dit.project.mycitygov.core.service.model;

import gr.hua.dit.project.mycitygov.core.model.RequestStatus;
import java.time.Instant;

/**
 * General view of a Request entity.
 */
public record RequestView(
        long id,
        UserView user,
        UserView assignedEmployee,
        ServiceDepartmentView department,
        RequestStatus status,
        String subject,
        String content,
        String protocolNumber,
        Instant submittedAt,
        Instant slaDeadline,
        String employeeComments,
        String attachmentUrl
) {}