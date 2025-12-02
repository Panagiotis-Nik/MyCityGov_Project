package gr.hua.dit.project.mycitygov.core.service.impl;

import gr.hua.dit.project.mycitygov.core.model.Appointment;
import gr.hua.dit.project.mycitygov.core.model.ServiceDepartment;
import gr.hua.dit.project.mycitygov.core.model.User;
import gr.hua.dit.project.mycitygov.core.model.UserType;
import gr.hua.dit.project.mycitygov.core.port.NotificationPort;
import gr.hua.dit.project.mycitygov.core.repository.AppointmentRepository;
import gr.hua.dit.project.mycitygov.core.repository.ServiceDepartmentRepository;
import gr.hua.dit.project.mycitygov.core.repository.UserRepository;
import gr.hua.dit.project.mycitygov.core.security.CurrentUserProvider;
import gr.hua.dit.project.mycitygov.core.service.AppointmentService;
import gr.hua.dit.project.mycitygov.core.service.mapper.AppointmentMapper;
import gr.hua.dit.project.mycitygov.core.service.model.AppointmentView;
import gr.hua.dit.project.mycitygov.core.service.model.BookAppointmentRequest;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Default implementation of {@link AppointmentService}.
 */
@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentMapper appointmentMapper;
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final ServiceDepartmentRepository departmentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final NotificationPort notificationPort;

    public AppointmentServiceImpl(final AppointmentMapper appointmentMapper,
                                  final AppointmentRepository appointmentRepository,
                                  final UserRepository userRepository,
                                  final ServiceDepartmentRepository departmentRepository,
                                  final CurrentUserProvider currentUserProvider,
                                  final NotificationPort notificationPort) {
        this.appointmentMapper = appointmentMapper;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.currentUserProvider = currentUserProvider;
        this.notificationPort = notificationPort;
    }

    // --- Utility Methods ---
    private Appointment getAppointmentById(long appointmentId) {
        return this.appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found with ID: " + appointmentId));
    }

    // --- User (Citizen) Methods ---

    @Override
    public AppointmentView bookAppointment(final BookAppointmentRequest bookAppointmentRequest) {
        // 1. Security check: Must be a CITIZEN
        final long userId = this.currentUserProvider.requiredCitizenId();

        // 2. Fetch Entities
        final User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        final User employee = this.userRepository.findById(bookAppointmentRequest.employeeId())
                .filter(u -> u.getType() == UserType.EMPLOYEE)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found or invalid type"));

        final ServiceDepartment department = this.departmentRepository.findById(bookAppointmentRequest.departmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found or inactive"));

        final Instant appointmentTime = bookAppointmentRequest.appointmentTime();
        if (appointmentTime.isBefore(Instant.now())) {
            throw new IllegalArgumentException("Appointment time must be in the future");
        }

        // 3. Business Rule: No overlapping appointments for the same employee at the exact time.
        if (this.appointmentRepository.existsByAssignedEmployeeIdAndAppointmentTimeAndCancelledIsFalse(employee.getId(), appointmentTime)) {
            throw new RuntimeException("The selected employee already has a confirmed appointment at this time.");
        }

        // 4. Create Appointment
        Appointment appointment = new Appointment();
        appointment.setUser(user);
        appointment.setDepartment(department);
        appointment.setAssignedEmployee(employee);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setConfirmed(false); // Default: needs employee confirmation

        appointment = this.appointmentRepository.save(appointment);

        // 5. Notification (to employee for confirmation)
        final String subject = "MyCityGov: Νέο Αίτημα Ραντεβού";
        final String content = String.format("Ο χρήστης %s %s ζητά ραντεβού μαζί σας στις %s.",
                user.getFirstName(), user.getLastName(), appointmentTime.toString());
        notificationPort.sendEmail(employee.getEmailAddress(), subject, content);

        return this.appointmentMapper.convertAppointmentToAppointmentView(appointment);
    }

    @Override
    public List<AppointmentView> getCitizenAppointments(long userId) {
        // Security check: only own appointments
        if (this.currentUserProvider.requiredUserId() != userId) {
            throw new SecurityException("Cannot view appointments of another user.");
        }
        return this.appointmentRepository.findAllByUserIdOrderByAppointmentTimeAsc(userId).stream()
                .map(this.appointmentMapper::convertAppointmentToAppointmentView)
                .toList();
    }

    @Override
    public AppointmentView cancelAppointment(long userId, long appointmentId) {
        final Appointment appointment = getAppointmentById(appointmentId);

        // Security check: only the owner can cancel
        if (appointment.getUser().getId() != userId) {
            throw new SecurityException("Not authorized to cancel this appointment.");
        }

        if (appointment.isCancelled()) {
            throw new IllegalArgumentException("Appointment is already cancelled.");
        }

        appointment.setCancelled(true);
        final Appointment saved = this.appointmentRepository.save(appointment);

        // Notify Employee
        final String subject = "MyCityGov: Ακύρωση Ραντεβού";
        final String content = String.format("Το ραντεβού με τον χρήστη %s στις %s ακυρώθηκε.",
                appointment.getUser().getLastName(), appointment.getAppointmentTime().toString());
        notificationPort.sendEmail(appointment.getAssignedEmployee().getEmailAddress(), subject, content);

        return this.appointmentMapper.convertAppointmentToAppointmentView(saved);
    }

    // --- Employee Methods ---

    @Override
    public List<AppointmentView> getEmployeeAppointments(long employeeId, Instant date) {
        // Security check: must be the assigned employee
        if (this.currentUserProvider.requiredEmployeeId() != employeeId) {
            throw new SecurityException("Cannot view appointments of another employee.");
        }

        // Simplified time range: 24 hours starting from the given date
        final Instant startOfDay = date.truncatedTo(ChronoUnit.DAYS);
        final Instant endOfDay = startOfDay.plus(1, ChronoUnit.DAYS);

        return this.appointmentRepository.findAllByAssignedEmployeeIdAndAppointmentTimeBetween(
                        employeeId, startOfDay, endOfDay).stream()
                .map(this.appointmentMapper::convertAppointmentToAppointmentView)
                .toList();
    }

    @Override
    public AppointmentView confirmAppointment(long employeeId, long appointmentId) {
        final Appointment appointment = getAppointmentById(appointmentId);

        // Security check: must be the assigned employee
        if (appointment.getAssignedEmployee().getId() != employeeId) {
            throw new SecurityException("Not authorized to confirm this appointment.");
        }

        if (appointment.isConfirmed() || appointment.isCancelled()) {
            throw new IllegalArgumentException("Appointment is already confirmed or cancelled.");
        }

        appointment.setConfirmed(true);
        final Appointment saved = this.appointmentRepository.save(appointment);

        // Notify User (Citizen)
        final String subject = "MyCityGov: Επιβεβαίωση Ραντεβού";
        final String content = String.format("Το ραντεβού σας με την %s στις %s επιβεβαιώθηκε.",
                appointment.getDepartment().getName(), appointment.getAppointmentTime().toString());
        notificationPort.sendEmail(appointment.getUser().getEmailAddress(), subject, content);

        return this.appointmentMapper.convertAppointmentToAppointmentView(saved);
    }
}