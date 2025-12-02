package gr.hua.dit.project.mycitygov.core.port;

/**
 * Port to external service for sending notifications (Email/SMS).
 */
public interface NotificationPort {

    /**
     * Sends an email notification.
     * @param recipientEmail The recipient's email address.
     * @param subject The email subject.
     * @param content The email body content.
     * @return True if the email was successfully sent.
     */
    boolean sendEmail(final String recipientEmail, final String subject, final String content);

    /**
     * Sends an SMS notification.
     * @param e164PhoneNumber The recipient's phone number in E.164 format.
     * @param content The SMS content.
     * @return True if the SMS was successfully sent.
     */
    boolean sendSms(final String e164PhoneNumber, final String content);
}