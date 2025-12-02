package gr.hua.dit.project.mycitygov.web.ui;

import gr.hua.dit.project.mycitygov.core.service.RequestService;
import gr.hua.dit.project.mycitygov.core.service.model.RequestView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * UI Controller for Admin Reports and Dashboard.
 */
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final RequestService requestService;

    public AdminController(RequestService requestService) {
        this.requestService = requestService;
    }

    @GetMapping("/dashboard")
    public String showAdminDashboard() {
        return "admin/dashboard";
    }

    @GetMapping("/requests/overdue")
    public String showOverdueRequests(Model model) {
        final List<RequestView> overdueRequests = requestService.getOverdueRequests();
        model.addAttribute("overdueRequests", overdueRequests);
        return "admin/overdue_requests";
    }
}