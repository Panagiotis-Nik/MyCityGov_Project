package gr.hua.dit.project.mycitygov.core.service.impl;

import gr.hua.dit.project.mycitygov.core.model.*;
import gr.hua.dit.project.mycitygov.core.port.NotificationPort;
import gr.hua.dit.project.mycitygov.core.repository.RequestRepository;
import gr.hua.dit.project.mycitygov.core.repository.ServiceDepartmentRepository;
import gr.hua.dit.project.mycitygov.core.repository.UserRepository;
import gr.hua.dit.project.mycitygov.core.security.CurrentUserProvider;
import gr.hua.dit.project.mycitygov.core.service.RequestService;
import gr.hua.dit.project.mycitygov.core.service.mapper.RequestMapper;
import gr.hua.dit.project.mycitygov.core.service.model.*;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class RequestServiceImpl implements RequestService {

    private static final Set<RequestStatus> ACTIVE_STATUSES = Set.of(
            RequestStatus.SUBMITTED,
            RequestStatus.RECEIVED,
            RequestStatus.IN_PROCESSING,
            RequestStatus.AWAITING_DOCS
    );

    private final RequestMapper requestMapper;
    private final RequestRepository requestRepository;
    private final UserRepository userRepository;
    private final ServiceDepartmentRepository departmentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationPort notificationPort;
    private final Validator validator;

    public RequestServiceImpl(final RequestMapper requestMapper,
                              final RequestRepository requestRepository,
                              final UserRepository userRepository,
                              final ServiceDepartmentRepository departmentRepository,
                              final CurrentUserProvider currentUserProvider,
                              final NotificationPort notificationPort,
                              final Validator validator) {
        this.requestMapper = requestMapper;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.currentUserProvider = currentUserProvider;
        this.notificationPort = notificationPort;
        this.validator = validator;
    }

    private Request getRequestById(long requestId) {
        return this.requestRepository.findById(requestId)
                .orElseThrow(() -> new EntityNotFoundException("Request not found with ID: " + requestId));
    }

    @Override
    public RequestView openRequest(final OpenRequestRequest openRequestRequest) {
        final long userId = this.currentUserProvider.requiredCitizenId();
        final User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        final ServiceDepartment department = this.departmentRepository.findById(openRequestRequest.departmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found"));

        Request request = new Request();
        request.setUser(user);
        request.setDepartment(department);
        request.setSubject(openRequestRequest.subject());
        request.setContent(openRequestRequest.content());
        request.setAttachmentUrl(openRequestRequest.attachmentUrl());
        request.setStatus(RequestStatus.SUBMITTED);
        request.setSubmittedAt(Instant.now());
        request.setProtocolNumber("MYC-REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        // Default SLA: 7 days from now
        request.setSlaDeadline(Instant.now().plus(7, ChronoUnit.DAYS));

        request = this.requestRepository.save(request);

        notificationPort.sendEmail(user.getEmailAddress(),
                "MyCityGov: Request Submitted " + request.getProtocolNumber(),
                "Your request has been submitted successfully.");

        return this.requestMapper.convertRequestToRequestView(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestView> getCitizenRequests(long userId) {
        if (this.currentUserProvider.requiredUserId() != userId) {
            throw new SecurityException("Cannot view requests of another user.");
        }
        return this.requestRepository.findAllByUserIdOrderBySubmittedAtDesc(userId).stream()
                .map(this.requestMapper::convertRequestToRequestView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RequestView> getCitizenRequestDetail(long userId, long requestId) {
        final Request request = getRequestById(requestId);
        if (request.getUser().getId() != userId) {
            return Optional.empty();
        }
        return Optional.of(this.requestMapper.convertRequestToRequestView(request));
    }

    // --- NEW METHOD IMPLEMENTATION ---
    @Override
    @Transactional(readOnly = true)
    public Optional<RequestView> getRequest(long requestId) {
        // Uses the repository's findById which fetches associations (User, Department)
        return this.requestRepository.findById(requestId)
                .map(this.requestMapper::convertRequestToRequestView);
    }
    // ---------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<RequestView> getEmployeeDepartmentRequests(long departmentId, List<RequestStatus> statuses) {
        this.currentUserProvider.requiredEmployeeId();
        return this.requestRepository.findAllByDepartmentIdAndStatusInOrderBySubmittedAtAsc(departmentId, statuses).stream()
                .map(this.requestMapper::convertRequestToRequestView)
                .toList();
    }

    @Override
    public RequestView assignRequestToEmployee(final long requestId, final long employeeId) {
        this.currentUserProvider.requireCurrentUser();

        final Request request = getRequestById(requestId);
        final User employee = this.userRepository.findById(employeeId)
                .filter(u -> u.getType() == UserType.EMPLOYEE)
                .orElseThrow(() -> new IllegalArgumentException("Target ID is not a valid Employee"));

        request.setAssignedEmployee(employee);
        request.setStatus(RequestStatus.RECEIVED);
        final Request saved = this.requestRepository.save(request);

        notificationPort.sendEmail(request.getUser().getEmailAddress(),
                "MyCityGov: Request Assigned",
                "Your request is now being handled by " + employee.getFirstName());

        return this.requestMapper.convertRequestToRequestView(saved);
    }

    @Override
    public RequestView updateRequestStatus(long requestId, UpdateRequestStatusRequest updateDto) {
        this.currentUserProvider.requireCurrentUser();

        final Request request = getRequestById(requestId);

        request.setStatus(updateDto.newStatus());
        request.setEmployeeComments(updateDto.comments());

        final Request saved = this.requestRepository.save(request);

        notificationPort.sendEmail(request.getUser().getEmailAddress(),
                "MyCityGov: Status Update",
                "New status: " + saved.getStatus());

        return this.requestMapper.convertRequestToRequestView(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RequestView> getOverdueRequests() {
        this.currentUserProvider.requiredAdminId();
        final Instant now = Instant.now().truncatedTo(ChronoUnit.DAYS);
        return this.requestRepository.findBySlaDeadlineBeforeAndStatusIn(now, ACTIVE_STATUSES.stream().toList()).stream()
                .map(this.requestMapper::convertRequestToRequestView)
                .toList();
    }
}