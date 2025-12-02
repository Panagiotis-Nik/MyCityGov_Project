package gr.hua.dit.project.mycitygov.core.service.mapper;

import gr.hua.dit.project.mycitygov.core.model.User;
import gr.hua.dit.project.mycitygov.core.service.model.UserView;
import org.springframework.stereotype.Component;

/**
 * Mapper to convert {@link User} to {@link UserView}.
 */
@Component
public class UserMapper {

    public UserView convertUserToUserView(final User user) {
        if (user == null) {
            return null;
        }
        // Assuming UserView has: long id, String idNumber, String firstName, String lastName, String emailAddress, UserType type
        return new UserView(
                user.getId(),
                user.getIdNumber(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmailAddress(),
                user.getType()
        );
    }
}