package gr.hua.dit.project.mycitygov.core.service;

import gr.hua.dit.project.mycitygov.core.model.RequestStatus;
import gr.hua.dit.project.mycitygov.core.service.model.OpenRequestRequest;
import gr.hua.dit.project.mycitygov.core.service.model.RequestView;
import gr.hua.dit.project.mycitygov.core.service.model.UpdateRequestStatusRequest;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing Requests/Applications.
 */
public interface RequestService {

    // Citizen methods
    RequestView openRequest(final OpenRequestRequest openRequestRequest);
    List<RequestView> getCitizenRequests(long userId);
    Optional<RequestView> getCitizenRequestDetail(long userId, long requestId);

    // General methods (Admin/Employee) - NEW
    Optional<RequestView> getRequest(long requestId);

    // Employee methods
    List<RequestView> getEmployeeDepartmentRequests(long departmentId, List<RequestStatus> statuses);
    RequestView assignRequestToEmployee(final long requestId, final long employeeId);
    RequestView updateRequestStatus(final long requestId, final UpdateRequestStatusRequest updateRequestStatusRequest);

    // Admin methods
    List<RequestView> getOverdueRequests();

}