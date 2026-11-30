package com.openchat.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtpEmail(String email, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("OpenChat AI - Email Verification");

        message.setText(
                "Hello,\n\n" +
                "Your OTP for OpenChat AI email verification is: " + otp +
                "\n\nThis OTP is valid for 5 minutes.\n\n" +
                "Thank you,\nOpenChat AI Team"
        );

        mailSender.send(message);
    }
}