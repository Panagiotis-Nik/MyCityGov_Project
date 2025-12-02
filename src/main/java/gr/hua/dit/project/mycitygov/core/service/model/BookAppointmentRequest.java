package gr.hua.dit.project.mycitygov.core.service.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

/**
 * DTO for a Citizen/User to book a new appointment.
 */
public record BookAppointmentRequest(
        @NotNull @Positive Long departmentId,
        @NotNull @Positive Long employeeId,
        @NotNull Instant appointmentTime
) {}