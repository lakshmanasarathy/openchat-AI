package com.openchat.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.openchat.entity.EmailOtp;
import com.openchat.repository.EmailOtpRepository;

@Service
public class OtpService {

    private final EmailOtpRepository emailOtpRepository;
    private final EmailService emailService;

    private final SecureRandom random = new SecureRandom();

    public OtpService(
            EmailOtpRepository emailOtpRepository,
            EmailService emailService) {

        this.emailOtpRepository = emailOtpRepository;
        this.emailService = emailService;
    }

    public void generateAndSendOtp(String email) {

        // Generate 6-digit OTP
        String otp = String.format("%06d", random.nextInt(1000000));

        // Delete previous OTP
        emailOtpRepository.deleteByEmail(email);

        // Create new OTP
        EmailOtp emailOtp = new EmailOtp();

        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        // Save OTP in MySQL
        emailOtpRepository.save(emailOtp);

        // Send OTP through email
        emailService.sendOtpEmail(email, otp);
    }
}