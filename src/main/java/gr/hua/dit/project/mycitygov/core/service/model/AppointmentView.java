package gr.hua.dit.project.mycitygov.core.service.model;

import java.time.Instant;

/**
 * General view of an Appointment entity.
 */
public record AppointmentView(
        long id,
        UserView user, // The user (citizen) who booked it
        UserView assignedEmployee,
        ServiceDepartmentView department,
        Instant appointmentTime,
        boolean confirmed,
        boolean cancelled,
        String reason
) {}