package gr.hua.dit.project.mycitygov.core.service.mapper;

import gr.hua.dit.project.mycitygov.core.model.Request;
import gr.hua.dit.project.mycitygov.core.service.model.RequestView;
import gr.hua.dit.project.mycitygov.core.service.model.ServiceDepartmentView;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert {@link Request} to {@link RequestView}.
 * (Assumes ServiceDepartmentMapper exists or we map directly)
 */
@Component
public class RequestMapper {

    private final UserMapper userMapper;

    public RequestMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public RequestView convertRequestToRequestView(final Request request) {
        if (request == null) {
            return null;
        }

        // Placeholder for Department mapping
        final ServiceDepartmentView departmentView = new ServiceDepartmentView(
                request.getDepartment().getId(),
                request.getDepartment().getName(),
                request.getDepartment().getDescription()
        );

        return new RequestView(
                request.getId(),
                this.userMapper.convertUserToUserView(request.getUser()),
                this.userMapper.convertUserToUserView(request.getAssignedEmployee()),
                departmentView,
                request.getStatus(),
                request.getSubject(),
                request.getContent(),
                request.getProtocolNumber(),
                request.getSubmittedAt(),
                request.getSlaDeadline(),
                request.getEmployeeComments(),
                request.getAttachmentUrl()
        );
    }
}