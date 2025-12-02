package gr.hua.dit.project.mycitygov.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Appointment with a Municipal Service.
 */
@Entity
@Table(
        name = "appointment",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_appointment_employee_time", columnNames = {"assigned_employee_id", "appointment_time"}),
                @UniqueConstraint(name = "uk_appointment_user_time", columnNames = {"user_id", "appointment_time"})
        }
)
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_appointment_user"))
    private User user; // Renamed from citizen to user

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false, foreignKey = @ForeignKey(name = "fk_appointment_department"))
    private ServiceDepartment department;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_id", nullable = false, foreignKey = @ForeignKey(name = "fk_appointment_employee"))
    private User assignedEmployee; // Employee who will handle the appointment

    @NotNull
    @Column(name = "appointment_time", nullable = false)
    private Instant appointmentTime;

    @Column(name = "confirmed", nullable = false)
    private boolean confirmed = false;

    @Column(name = "cancelled", nullable = false)
    private boolean cancelled = false;

    @Column(name = "reason")
    private String reason;


    // Default constructor for JPA
    public Appointment() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public ServiceDepartment getDepartment() { return department; }
    public void setDepartment(ServiceDepartment department) { this.department = department; }

    public User getAssignedEmployee() { return assignedEmployee; }
    public void setAssignedEmployee(User assignedEmployee) { this.assignedEmployee = assignedEmployee; }

    public Instant getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(Instant appointmentTime) { this.appointmentTime = appointmentTime; }

    public boolean isConfirmed() { return confirmed; }
    public void setConfirmed(boolean confirmed) { this.confirmed = confirmed; }

    public boolean isCancelled() { return cancelled; }
    public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}