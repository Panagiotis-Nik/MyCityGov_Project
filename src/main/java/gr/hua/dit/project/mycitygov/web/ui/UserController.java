package gr.hua.dit.project.mycitygov.web.ui;

import gr.hua.dit.project.mycitygov.core.security.CurrentUserProvider;
import gr.hua.dit.project.mycitygov.core.service.UserService;
import gr.hua.dit.project.mycitygov.core.service.model.UserView;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * UI controller for managing user profile and dashboard (replaces ProfileController).
 */
@Controller
public class UserController {

    // We assume the CurrentUser is passed to the model via an Advice (see next file)

    @GetMapping("/")
    public String showHomepage() {
        // Will redirect to profile if authenticated (handled by base template check)
        return "homepage";
    }

    @GetMapping("/profile")
    public String showProfile() {
        // Renders profile.html, which uses 'me' (CurrentUser) provided by the Advice
        return "profile";
    }
}