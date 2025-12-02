package gr.hua.dit.project.mycitygov.core.security;

import gr.hua.dit.project.mycitygov.core.model.UserType;

/**
 * DTO representing the currently authenticated user.
 */
// FIXED: Added firstName and lastName to enable Thymeleaf access in profile.html
public record CurrentUser(long id, String idNumber, String emailAddress, UserType type, String firstName, String lastName) {
    // Helper method to display full information in the UI
    public String displayInfo() {
        return String.format("%s %s (%s) [%s]", firstName, lastName, emailAddress, type.name());
    }
}