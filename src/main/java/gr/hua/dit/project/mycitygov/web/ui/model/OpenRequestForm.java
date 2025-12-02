package gr.hua.dit.project.mycitygov.web.ui.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Form backing object for the "New Request" UI page.
 * This POJO defines the fields (departmentId, subject, etc.) used in the HTML form.
 */
public class OpenRequestForm {

    @NotNull(message = "Please select a department")
    @Positive(message = "Invalid department selection")
    private Long departmentId;

    @NotNull(message = "Subject is required")
    @NotBlank(message = "Subject cannot be empty")
    @Size(max = 255, message = "Subject must be less than 255 characters")
    private String subject;

    @NotNull(message = "Content is required")
    @NotBlank(message = "Content cannot be empty")
    @Size(max = 2000, message = "Content must be less than 2000 characters")
    private String content;

    @Size(max = 255, message = "URL is too long")
    private String attachmentUrl;

    // Default Constructor
    public OpenRequestForm() {}

    // Getters and Setters
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAttachmentUrl() { return attachmentUrl; }
    public void setAttachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; }
}