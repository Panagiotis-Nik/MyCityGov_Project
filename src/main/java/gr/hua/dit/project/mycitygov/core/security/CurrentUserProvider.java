package gr.hua.dit.project.mycitygov.core.security;

import gr.hua.dit.project.mycitygov.core.model.UserType;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Component for providing the currently authenticated user details, abstracted from Spring Security.
 * This class is crucial for performing authorization checks in the Service layer.
 */
@Component
public final class CurrentUserProvider {

    /**
     * Retrieves the current user from the SecurityContext, if authenticated.
     * Maps the internal ApplicationUserDetails to the public CurrentUser record.
     * @return An Optional containing the CurrentUser, or empty if not authenticated.
     */
    public Optional<CurrentUser> getCurrentUser() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // Check if authentication object is null, anonymous, or unauthenticated
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.empty();
        }

        // Extract ApplicationUserDetails and map to CurrentUser
        if (authentication.getPrincipal() instanceof ApplicationUserDetails userDetails) {
            return Optional.of(new CurrentUser(
                    userDetails.userId(),
                    userDetails.idNumber(),
                    userDetails.getUsername(), // Email address
                    userDetails.type(),
                    userDetails.firstName(),
                    userDetails.lastName()
            ));
        }
        return Optional.empty();
    }

    /**
     * Returns the current user, throwing a SecurityException if no user is authenticated.
     * @return The authenticated CurrentUser.
     */
    public CurrentUser requireCurrentUser() {
        return this.getCurrentUser().orElseThrow(() -> new SecurityException("User not authenticated"));
    }

    /**
     * Returns the ID of the authenticated user, regardless of role.
     */
    public long requiredUserId() {
        return this.requireCurrentUser().id();
    }

    /**
     * Returns the ID of the authenticated user, requiring the role to be CITIZEN.
     */
    public long requiredCitizenId() {
        final var currentUser = this.requireCurrentUser();
        if (currentUser.type() != UserType.CITIZEN) throw new SecurityException("Role 'citizen' required");
        return currentUser.id();
    }

    /**
     * Returns the ID of the authenticated user, requiring the role to be EMPLOYEE.
     */
    public long requiredEmployeeId() {
        final var currentUser = this.requireCurrentUser();
        if (currentUser.type() != UserType.EMPLOYEE) throw new SecurityException("Role 'employee' required");
        return currentUser.id();
    }

    /**
     * Returns the ID of the authenticated user, requiring the role to be ADMIN.
     */
    public long requiredAdminId() {
        final var currentUser = this.requireCurrentUser();
        if (currentUser.type() != UserType.ADMIN) throw new SecurityException("Role 'admin' required");
        return currentUser.id();
    }
}