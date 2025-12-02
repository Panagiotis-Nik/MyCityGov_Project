package gr.hua.dit.project.mycitygov.core.service.model;

import gr.hua.dit.project.mycitygov.core.model.UserType;

/**
 * General view of a User entity.
 */
public record UserView(
        long id,
        String idNumber,
        String firstName,
        String lastName,
        String emailAddress,
        UserType type
) {
    public String fullName() {
        return this.firstName + " " + this.lastName;
    }
}