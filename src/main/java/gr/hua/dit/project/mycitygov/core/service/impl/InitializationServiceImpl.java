package gr.hua.dit.project.mycitygov.core.service.impl;

import gr.hua.dit.project.mycitygov.core.model.ServiceDepartment;
import gr.hua.dit.project.mycitygov.core.model.UserType;
import gr.hua.dit.project.mycitygov.core.repository.ServiceDepartmentRepository;
import gr.hua.dit.project.mycitygov.core.service.UserService;
import gr.hua.dit.project.mycitygov.core.service.model.CreateUserRequest;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Initializes application with default users and departments.
 */
@Service
public class InitializationServiceImpl {

    private static final Logger LOGGER = LoggerFactory.getLogger(InitializationServiceImpl.class);

    private final UserService userService;
    private final ServiceDepartmentRepository departmentRepository;
    private final AtomicBoolean initialized;

    public InitializationServiceImpl(final UserService userService,
                                     final ServiceDepartmentRepository departmentRepository) {
        if (userService == null) throw new NullPointerException();
        if (departmentRepository == null) throw new NullPointerException();
        this.userService = userService;
        this.departmentRepository = departmentRepository;
        this.initialized = new AtomicBoolean(false);
    }

    @PostConstruct
    public void populateDatabaseWithInitialData() {
        final boolean alreadyInitialized = this.initialized.getAndSet(true);
        if (alreadyInitialized) {
            LOGGER.warn("Database initialization skipped: initial data has already been populated.");
            return;
        }
        LOGGER.info("Starting database initialization with initial data...");

        // 1. Create Users (Admin, Employee, Citizen)
        final List<CreateUserRequest> createUserRequestList = List.of(
                // User ID 1: ADMIN
                new CreateUserRequest(
                        UserType.ADMIN,
                        "000000001",
                        "Admin",
                        "User",
                        "admin@mycitygov.gr",
                        "12345678"
                ),
                // User ID 2: EMPLOYEE
                new CreateUserRequest(
                        UserType.EMPLOYEE,
                        "000000002",
                        "Employee",
                        "Public",
                        "employee@mycitygov.gr",
                        "12345678"
                ),
                // User ID 3: CITIZEN
                new CreateUserRequest(
                        UserType.CITIZEN,
                        "000000003",
                        "Test",
                        "Citizen",
                        "citizen@mycitygov.gr",
                        "12345678"
                )
        );
        for (final var createUserRequest : createUserRequestList) {
            this.userService.createUser(createUserRequest);
        }

        // 2. Create Service Departments
        // FIXED: Replaced Double Brace Initialization {{ }} with standard object creation
        // to avoid "InitializationServiceImpl$1 is not an entity" error.
        List<ServiceDepartment> departmentList = new ArrayList<>();

        ServiceDepartment kep = new ServiceDepartment();
        kep.setName("ΚΕΠ");
        kep.setDescription("Κέντρο Εξυπηρέτησης Πολιτών");
        kep.setActive(true);
        departmentList.add(kep);

        ServiceDepartment tech = new ServiceDepartment();
        tech.setName("Τεχνική Υπηρεσία");
        tech.setDescription("Υπηρεσία τεχνικών έργων και αναφορών");
        tech.setActive(true);
        departmentList.add(tech);

        ServiceDepartment social = new ServiceDepartment();
        social.setName("Κοινωνική Υπηρεσία");
        social.setDescription("Υπηρεσία κοινωνικής πρόνοιας");
        social.setActive(true);
        departmentList.add(social);

        ServiceDepartment light = new ServiceDepartment();
        light.setName("Υπηρεσία Φωτισμού");
        light.setDescription("Υπηρεσία αναφοράς βλαβών φωτισμού");
        light.setActive(true);
        departmentList.add(light);

        this.departmentRepository.saveAll(departmentList);

        LOGGER.info("Database initialization completed successfully.");
    }
}