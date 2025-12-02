package gr.hua.dit.project.mycitygov.core.service;

import gr.hua.dit.project.mycitygov.core.service.model.CreateUserRequest;
import gr.hua.dit.project.mycitygov.core.service.model.CreateUserResult;
import gr.hua.dit.project.mycitygov.core.service.model.UserView;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing User (Citizen, Employee, Admin).
 */
public interface UserService {

    CreateUserResult createUser(final CreateUserRequest createUserRequest);

    Optional<UserView> getUser(final long userId);

    List<UserView> findAllEmployees();

    List<UserView> findAllAdmins();
}