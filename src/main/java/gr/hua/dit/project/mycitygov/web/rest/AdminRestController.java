package gr.hua.dit.project.mycitygov.web.rest;

import gr.hua.dit.project.mycitygov.core.service.RequestService;
import gr.hua.dit.project.mycitygov.core.service.model.RequestView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller for Admin functionality (Accessed by JWT, requires ADMIN role).
 */
@RestController
@RequestMapping("/api/v1/admin")
@SecurityRequirement(name = "BearerAuth")
public class AdminRestController {

    private final RequestService requestService;

    public AdminRestController(RequestService requestService) {
        this.requestService = requestService;
    }

    /**
     * ADMIN: Get list of overdue requests (SLA breached).
     */
    @Operation(summary = "Get all overdue requests (Admin access only)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/requests/overdue")
    public ResponseEntity<List<RequestView>> getOverdueRequests() {
        final List<RequestView> overdueList = requestService.getOverdueRequests();
        return ResponseEntity.ok(overdueList);
    }

    // @future Endpoint for managing departments (create/activate/deactivate)
}