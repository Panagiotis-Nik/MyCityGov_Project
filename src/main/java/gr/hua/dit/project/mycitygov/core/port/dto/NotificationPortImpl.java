package gr.hua.dit.project.mycitygov.core.port.impl;

import gr.hua.dit.project.mycitygov.core.port.NotificationPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Implementation of NotificationPort.
 * Logs notifications to the console (Mock implementation).
 */
@Service
public class NotificationPortImpl implements NotificationPort {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationPortImpl.class);

    @Override
    public boolean sendEmail(String recipientEmail, String subject, String content) {
        LOGGER.info("SENDING EMAIL to [{}]: Subject: [{}], Body: [{}]", recipientEmail, subject, content);
        return true;
    }

    @Override
    public boolean sendSms(String e164PhoneNumber, String content) {
        LOGGER.info("SENDING SMS to [{}]: [{}]", e164PhoneNumber, content);
        return true;
    }
}