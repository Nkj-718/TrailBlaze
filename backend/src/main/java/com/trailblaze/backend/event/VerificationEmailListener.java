
package com.trailblaze.backend.event;

import com.trailblaze.backend.service.EmailService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class VerificationEmailListener {

    private static final Logger logger =
            LoggerFactory.getLogger(VerificationEmailListener.class);

    private final EmailService emailService;

    public VerificationEmailListener(EmailService emailService) {
        this.emailService = emailService;
    }

    @Async("emailTaskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleVerificationEmail(VerificationEmailEvent event) {

        try {
            emailService.sendVerificationEmail(
                    event.recipient(),
                    event.verificationToken()
            );

            logger.info(
                    "Verification email sent successfully to {}",
                    event.recipient()
            );

        } catch (Exception exception) {
            logger.error(
                    "Failed to send verification email to {}",
                    event.recipient(),
                    exception
            );
        }
    }
}
