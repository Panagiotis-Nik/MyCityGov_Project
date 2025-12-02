package gr.hua.dit.project.mycitygov.web.rest;

import gr.hua.dit.project.mycitygov.core.security.CurrentUserProvider;
import gr.hua.dit.project.mycitygov.core.service.AppointmentService;
import gr.hua.dit.project.mycitygov.core.service.model.AppointmentView;
import gr.hua.dit.project.mycitygov.core.service.model.BookAppointmentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller for Appointments (Accessed by JWT).
 */
@RestController
@RequestMapping("/api/v1/appointments")
@SecurityRequirement(name = "BearerAuth")
public class AppointmentRestController {

    private final AppointmentService appointmentService;
    private final CurrentUserProvider currentUserProvider;

    public AppointmentRestController(AppointmentService appointmentService, CurrentUserProvider currentUserProvider) {
        this.appointmentService = appointmentService;
        this.currentUserProvider = currentUserProvider;
    }

    /**
     * CITIZEN: Books a new appointment.
     */
    @Operation(summary = "Book a new appointment")
    @PreAuthorize("hasRole('CITIZEN')")
    @PostMapping
    public ResponseEntity<AppointmentView> bookAppointment(@Valid @RequestBody BookAppointmentRequest requestDto) {
        final AppointmentView appointmentView = appointmentService.bookAppointment(requestDto);
        return ResponseEntity.ok(appointmentView);
    }

    /**
     * Retrieves all appointments for the authenticated user (Citizen).
     */
    @Operation(summary = "Get appointments by authenticated user (Citizen only)")
    @PreAuthorize("hasRole('CITIZEN')")
    @GetMapping("/me")
    public ResponseEntity<List<AppointmentView>> getMyAppointments() {
        final long userId = currentUserProvider.requiredUserId();
        final List<AppointmentView> appointmentList = appointmentService.getCitizenAppointments(userId);
        return ResponseEntity.ok(appointmentList);
    }

    /**
     * EMPLOYEE: Confirms a specific appointment.
     */
    @Operation(summary = "Confirm an appointment (Employee only)")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @PostMapping("/{appointmentId}/confirm")
    public ResponseEntity<AppointmentView> confirmAppointment(@PathVariable Long appointmentId) {
        final long employeeId = currentUserProvider.requiredEmployeeId();
        final AppointmentView appointmentView = appointmentService.confirmAppointment(employeeId, appointmentId);
        return ResponseEntity.ok(appointmentView);
    }
}