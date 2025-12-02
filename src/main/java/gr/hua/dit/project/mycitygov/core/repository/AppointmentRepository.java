package gr.hua.dit.project.mycitygov.core.repository;

import gr.hua.dit.project.mycitygov.core.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Repository for Appointment entity.
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findAllByUserIdOrderByAppointmentTimeAsc(long userId);

    List<Appointment> findAllByAssignedEmployeeIdAndAppointmentTimeBetween(long employeeId, Instant start, Instant end);

    // Checks for overlapping appointments for the same employee at the exact time
    boolean existsByAssignedEmployeeIdAndAppointmentTimeAndCancelledIsFalse(long employeeId, Instant appointmentTime);
}