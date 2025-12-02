package gr.hua.dit.project.mycitygov.core.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * User Request/Application (e.g., Certificate, Reporting a Problem).
 */
@Entity
@Table(name = "request")
public final class Request {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_request_user"))
    private User user; // Renamed from citizen to user

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false, foreignKey = @ForeignKey(name = "fk_request_department"))
    private ServiceDepartment department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_employee_id", foreignKey = @ForeignKey(name = "fk_request_employee"))
    private User assignedEmployee; // An employee is also a User

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private RequestStatus status;

    @NotNull
    @NotBlank
    @Size(max = 255)
    @Column(name = "subject", length = 255)
    private String subject;

    @NotNull
    @NotBlank
    @Size(max = 2000)
    @Column(name = "content", length = 2000)
    private String content;

    @Column(name = "protocol_number", unique = true)
    private String protocolNumber;

    @CreationTimestamp
    @Column(name = "submitted_at", nullable = false, updatable = false)
    private Instant submittedAt;

    @Column(name = "sla_deadline") // Service Level Agreement Deadline
    private Instant slaDeadline;

    @Size(max = 2000)
    @Column(name = "employee_comments", length = 2000)
    private String employeeComments;

    @Size(max = 255)
    @Column(name = "attachment_url", length = 255) // URL to the external file storage
    private String attachmentUrl;


    // Default constructor for JPA
    public Request() {
        this.status = RequestStatus.SUBMITTED;
        // Example SLA: 7 days
        this.slaDeadline = Instant.now().plus(7, ChronoUnit.DAYS);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public ServiceDepartment getDepartment() { return department; }
    public void setDepartment(ServiceDepartment department) { this.department = department; }

    public User getAssignedEmployee() { return assignedEmployee; }
    public void setAssignedEmployee(User assignedEmployee) { this.assignedEmployee = assignedEmployee; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getProtocolNumber() { return protocolNumber; }
    public void setProtocolNumber(String protocolNumber) { this.protocolNumber = protocolNumber; }

    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }

    public Instant getSlaDeadline() { return slaDeadline; }
    public void setSlaDeadline(Instant slaDeadline) { this.slaDeadline = slaDeadline; }

    public String getEmployeeComments() { return employeeComments; }
    public void setEmployeeComments(String employeeComments) { this.employeeComments = employeeComments; }

    public String getAttachmentUrl() { return attachmentUrl; }
    public void setAttachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; }
}