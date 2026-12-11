package com.addon.eventplatform.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Sends plain-text emails, with a safe console fallback. When {@code app.mail.enabled}
 * is false (the default) or no mail sender is configured, the message is logged
 * instead of sent — so local dev and tests work without an SMTP account, and a
 * mail outage never breaks registration.
 */
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean enabled;
    private final String from;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider,
                        @Value("${app.mail.enabled:false}") boolean enabled,
                        @Value("${app.mail.from:no-reply@eventplatform.local}") String from) {
        this.mailSenderProvider = mailSenderProvider;
        this.enabled = enabled;
        this.from = from;
    }

    /** Best-effort send: never throws, so a mail failure can't fail the caller's transaction. */
    public void send(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            log.info("[email skipped: no recipient] subject={}", subject);
            return;
        }
        JavaMailSender sender = enabled ? mailSenderProvider.getIfAvailable() : null;
        if (sender == null) {
            log.info("""
                    [email: console fallback]
                    To:      {}
                    Subject: {}
                    {}
                    """, to, subject, body);
            return;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(to);
            msg.setSubject(subject);
            msg.setText(body);
            sender.send(msg);
            log.info("Sent email to {} (subject: {})", to, subject);
        } catch (Exception e) {
            // Log and swallow — registration must succeed even if email delivery fails.
            log.warn("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
