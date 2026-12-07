package com.trailblaze.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String senderAddress;
    private final String frontendUrl;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String senderAddress,
            @Value("${app.frontend-url}") String frontendUrl) {
        this.mailSender = mailSender;
        this.senderAddress = senderAddress;
        this.frontendUrl = frontendUrl;
    }

    public void sendVerificationEmail(String recipient, String rawToken) {
        String verificationLink =
                frontendUrl + "/verify-email?token=" + rawToken;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(recipient);
        message.setSubject("Verify your TrailBlaze account");

        message.setText(
                "Welcome to TrailBlaze!\n\n"
                + "Please verify your email address using the link below:\n\n"
                + verificationLink + "\n\n"
                + "This link expires in 24 hours.\n"
                + "If you did not create this account, you can ignore this email."
        );

        mailSender.send(message);
    }
}