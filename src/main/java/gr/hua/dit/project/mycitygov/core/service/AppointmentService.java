package gr.hua.dit.project.mycitygov.core.service;

import gr.hua.dit.project.mycitygov.core.service.model.AppointmentView;
import gr.hua.dit.project.mycitygov.core.service.model.BookAppointmentRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing Appointments.
 */
// The original file was wrongly defined as an interface named *ServiceImpl. Corrected to be the proper interface.
public interface AppointmentService {

    // Citizen methods (referring to the User context)
    AppointmentView bookAppointment(final BookAppointmentRequest bookAppointmentRequest);
    List<AppointmentView> getCitizenAppointments(long userId);
    AppointmentView cancelAppointment(long userId, long appointmentId);

    // Employee methods
    List<AppointmentView> getEmployeeAppointments(long employeeId, Instant date);
    AppointmentView confirmAppointment(long employeeId, long appointmentId);
}