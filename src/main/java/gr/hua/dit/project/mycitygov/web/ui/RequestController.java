package gr.hua.dit.project.mycitygov.web.ui;

import gr.hua.dit.project.mycitygov.core.security.CurrentUserProvider;
import gr.hua.dit.project.mycitygov.core.service.RequestService;
import gr.hua.dit.project.mycitygov.core.service.model.OpenRequestRequest;
import gr.hua.dit.project.mycitygov.core.service.model.RequestView;
import gr.hua.dit.project.mycitygov.web.ui.model.OpenRequestForm;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * UI Controller for handling Request pages.
 * Mapped to /tickets to match user preference for URL structure.
 */
@Controller
@RequestMapping("/tickets")
public class RequestController {

    private final RequestService requestService;
    private final CurrentUserProvider currentUserProvider;

    public RequestController(RequestService requestService, CurrentUserProvider currentUserProvider) {
        this.requestService = requestService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("")
    public String listRequests(Model model) {
        long userId = currentUserProvider.requiredUserId();
        List<RequestView> requests = requestService.getCitizenRequests(userId);
        model.addAttribute("requests", requests);
        // Must match tickets.html in templates folder
        return "tickets";
    }

    @PreAuthorize("hasRole('CITIZEN')")
    @GetMapping("/new")
    public String showNewRequestForm(Model model) {
        // Provide the form object expected by the template (th:object="${openRequest}")
        model.addAttribute("openRequest", new OpenRequestForm());
        // Must match new_ticket.html in templates folder
        return "new_ticket";
    }

    @PreAuthorize("hasRole('CITIZEN')")
    @PostMapping("/new")
    public String handleNewRequest(
            @Valid @ModelAttribute("openRequest") OpenRequestForm form,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            return "new_ticket"; // Return to form on error
        }

        OpenRequestRequest requestDto = new OpenRequestRequest(
                form.getDepartmentId(),
                form.getSubject(),
                form.getContent(),
                form.getAttachmentUrl()
        );

        RequestView createdRequest = requestService.openRequest(requestDto);
        // Redirect to the detail page of the newly created ticket
        return "redirect:/tickets/" + createdRequest.id();
    }

    @GetMapping("/{requestId}")
    public String requestDetail(@PathVariable Long requestId, Model model) {
        long userId = currentUserProvider.requiredUserId();
        RequestView request = requestService.getCitizenRequestDetail(userId, requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));

        model.addAttribute("request", request);
        // Must match ticket.html in templates folder
        return "ticket";
    }
}