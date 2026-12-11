
package com.example.BankManagementSystem.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendStaffInvitation(
            String recipientEmail,
            String firstName,
            String invitationToken) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);

        message.setSubject(
                "Bank Management System - Staff Invitation"
        );

        message.setText(
                "Hello " + firstName + ",\n\n"
                        + "You have been invited to join our Bank Management System.\n\n"
                        + "Your invitation token is:\n"
                        + invitationToken + "\n\n"
                        + "This invitation is valid for 24 hours.\n\n"
                        + "Please use this token to complete your account registration.\n\n"
                        + "If you were not expecting this invitation, please ignore this email.\n\n"
                        + "Regards,\n"
                        + "Bank Management System"
        );

        mailSender.send(message);
    }
}
