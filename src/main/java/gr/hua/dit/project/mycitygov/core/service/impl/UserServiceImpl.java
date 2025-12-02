    package gr.hua.dit.project.mycitygov.core.service.impl;

    import gr.hua.dit.project.mycitygov.core.model.User;
    import gr.hua.dit.project.mycitygov.core.model.UserType;
    import gr.hua.dit.project.mycitygov.core.port.NotificationPort;
    import gr.hua.dit.project.mycitygov.core.port.UserIdPort;
    import gr.hua.dit.project.mycitygov.core.port.dto.UserIdValidationResult;
    import gr.hua.dit.project.mycitygov.core.repository.UserRepository;
    import gr.hua.dit.project.mycitygov.core.service.UserService;
    import gr.hua.dit.project.mycitygov.core.service.mapper.UserMapper;
    import gr.hua.dit.project.mycitygov.core.service.model.CreateUserRequest;
    import gr.hua.dit.project.mycitygov.core.service.model.CreateUserResult;
    import gr.hua.dit.project.mycitygov.core.service.model.UserView;
    import jakarta.validation.ConstraintViolation;
    import jakarta.validation.Validator;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    import org.springframework.security.crypto.password.PasswordEncoder;
    import org.springframework.stereotype.Service;

    import java.util.List;
    import java.util.Optional;
    import java.util.Set;

    /**
     * Default implementation of {@link UserService}.
     */
    @Service
    public class UserServiceImpl implements UserService {

        private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);

        private final Validator validator;
        private final PasswordEncoder passwordEncoder;
        private final UserRepository userRepository;
        private final UserMapper userMapper;
        private final UserIdPort userIdPort;
        private final NotificationPort notificationPort;

        public UserServiceImpl(final Validator validator,
                               final PasswordEncoder passwordEncoder,
                               final UserRepository userRepository,
                               final UserMapper userMapper,
                               final UserIdPort userIdPort, // Corrected Port interface
                               final NotificationPort notificationPort) {
            // Null checks...
            this.validator = validator;
            this.passwordEncoder = passwordEncoder;
            this.userRepository = userRepository;
            this.userMapper = userMapper;
            this.userIdPort = userIdPort;
            this.notificationPort = notificationPort;
        }

        @Override
        public CreateUserResult createUser(final CreateUserRequest createUserRequest) {
            if (createUserRequest == null) return CreateUserResult.fail("Request cannot be null");

            // 1. DTO validation (Bean Validation)
            final Set<ConstraintViolation<CreateUserRequest>> requestViolations = this.validator.validate(createUserRequest);
            if (!requestViolations.isEmpty()) {
                final String reason = requestViolations.stream().map(v -> v.getPropertyPath() + ": " + v.getMessage()).reduce("", (a, b) -> a + b + "\n");
                return CreateUserResult.fail(reason);
            }

            // Unpack
            final UserType type = createUserRequest.type();
            final String idNumber = createUserRequest.idNumber().strip();
            final String firstName = createUserRequest.firstName().strip();
            final String lastName = createUserRequest.lastName().strip();
            final String emailAddress = createUserRequest.emailAddress().strip();
            final String rawPassword = createUserRequest.rawPassword();

            // 2. Business Rules & Uniqueness Checks
            if (this.userRepository.existsByIdNumberIgnoreCase(idNumber)) {
                return CreateUserResult.fail("ID Number (AFM/AMKA) already registered");
            }
            if (this.userRepository.existsByEmailAddressIgnoreCase(emailAddress)) {
                return CreateUserResult.fail("Email Address already registered");
            }

            // 3. External Validation (Mock Gov Login) - Only required for CITIZEN role
            if (type == UserType.CITIZEN) {
                final UserIdValidationResult validationResult = this.userIdPort.validateUserId(idNumber);
                if (!validationResult.exists()) {
                    return CreateUserResult.fail("ID Number validation failed (Gov ID not recognized)");
                }
            }

            // 4. Persistence
            final String hashedPassword = this.passwordEncoder.encode(rawPassword);

            User user = new User();
            user.setIdNumber(idNumber);
            user.setType(type);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmailAddress(emailAddress);
            user.setPasswordHash(hashedPassword);

            user = this.userRepository.save(user);

            // 5. Notification
            this.notificationPort.sendEmail(
                    user.getEmailAddress(),
                    "MyCityGov: Εγγραφή Ολοκληρώθηκε",
                    String.format("Καλώς ήρθατε στο MyCityGov, %s. Χρησιμοποιήστε το email σας (%s) για σύνδεση.",
                            user.getFirstName(), user.getEmailAddress())
            );

            final UserView userView = this.userMapper.convertUserToUserView(user);
            return CreateUserResult.success(userView);
        }

        @Override
        public Optional<UserView> getUser(final long userId) {
            return this.userRepository.findById(userId)
                    .map(this.userMapper::convertUserToUserView);
        }

        @Override
        public List<UserView> findAllEmployees() {
            return this.userRepository.findAllByTypeOrderByLastName(UserType.EMPLOYEE).stream()
                    .map(this.userMapper::convertUserToUserView)
                    .toList();
        }

        @Override
        public List<UserView> findAllAdmins() {
            return this.userRepository.findAllByTypeOrderByLastName(UserType.ADMIN).stream()
                    .map(this.userMapper::convertUserToUserView)
                    .toList();
        }
    }