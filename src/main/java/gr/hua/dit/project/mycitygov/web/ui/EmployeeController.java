package gr.hua.dit.project.mycitygov.web.ui;

import gr.hua.dit.project.mycitygov.core.model.RequestStatus;
import gr.hua.dit.project.mycitygov.core.model.UserType;
import gr.hua.dit.project.mycitygov.core.security.CurrentUserProvider;
import gr.hua.dit.project.mycitygov.core.service.RequestService;
import gr.hua.dit.project.mycitygov.core.service.model.RequestView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * UI Controller for Employee Dashboard and Request Management.
 * Assumes a fixed departmentId for the employee for simplicity.
 */
@Controller
@RequestMapping("/employee")
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeController {

    private final RequestService requestService;
    private final CurrentUserProvider currentUserProvider;

    public EmployeeController(RequestService requestService, CurrentUserProvider currentUserProvider) {
        this.requestService = requestService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/dashboard")
    public String showEmployeeDashboard(Model model, @RequestParam(defaultValue = "1") long departmentId) {
        // 1. Security check (although @PreAuthorize is present, we enforce type)
        currentUserProvider.requiredEmployeeId();

        // For simplicity, we hardcode the departmentId to 1 (e.g., KEP) or use the parameter.
        // In a real application, this ID would be fetched from the employee's User entity.
        if (departmentId <= 0) departmentId = 1;

        // 2. Load requests that are submitted or received, belonging to this department
        List<RequestStatus> activeStatuses = List.of(
                RequestStatus.SUBMITTED,
                RequestStatus.RECEIVED,
                RequestStatus.IN_PROCESSING,
                RequestStatus.AWAITING_DOCS
        );

        final List<RequestView> activeRequests = requestService.getEmployeeDepartmentRequests(
                departmentId, activeStatuses
        );

        model.addAttribute("departmentId", departmentId);
        model.addAttribute("activeRequests", activeRequests);
        model.addAttribute("isEmployee", true);

        return "employee/dashboard";
    }

    // Future functionality: Handling appointment list, updating specific request status forms, etc.
}