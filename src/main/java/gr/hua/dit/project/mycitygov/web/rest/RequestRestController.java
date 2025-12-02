package gr.hua.dit.project.mycitygov.web.rest;

import gr.hua.dit.project.mycitygov.core.security.CurrentUserProvider;
import gr.hua.dit.project.mycitygov.core.service.RequestService;
import gr.hua.dit.project.mycitygov.core.service.model.OpenRequestRequest;
import gr.hua.dit.project.mycitygov.core.service.model.RequestView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Requests/Applications (Accessed by JWT).
 */
@RestController
@RequestMapping("/api/v1/requests")
@SecurityRequirement(name = "BearerAuth") // Require JWT for all endpoints in this controller
public class RequestRestController {

    private final RequestService requestService;
    private final CurrentUserProvider currentUserProvider;

    public RequestRestController(RequestService requestService, CurrentUserProvider currentUserProvider) {
        this.requestService = requestService;
        this.currentUserProvider = currentUserProvider;
    }

    /**
     * CITIZEN: Opens a new request.
     */
    @Operation(summary = "Submit a new request")
    @PreAuthorize("hasRole('CITIZEN')")
    @PostMapping
    public ResponseEntity<RequestView> openRequest(@Valid @RequestBody OpenRequestRequest requestDto) {
        // The service layer automatically attaches the authenticated user's ID
        final RequestView requestView = requestService.openRequest(requestDto);
        return ResponseEntity.ok(requestView);
    }

    /**
     * Retrieves all requests submitted by the authenticated user.
     */
    @Operation(summary = "Get requests by authenticated user (Citizen only)")
    @PreAuthorize("hasRole('CITIZEN')")
    @GetMapping("/me")
    public ResponseEntity<List<RequestView>> getMyRequests() {
        final long userId = currentUserProvider.requiredUserId();
        final List<RequestView> requestList = requestService.getCitizenRequests(userId);
        return ResponseEntity.ok(requestList);
    }

    /**
     * EMPLOYEE: Assigns a request to themselves.
     */
    @Operation(summary = "Assign request to employee")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/{requestId}/assign")
    public ResponseEntity<RequestView> assignRequest(@PathVariable Long requestId) {
        final long employeeId = currentUserProvider.requiredEmployeeId();
        final RequestView requestView = requestService.assignRequestToEmployee(requestId, employeeId);
        return ResponseEntity.ok(requestView);
    }
}