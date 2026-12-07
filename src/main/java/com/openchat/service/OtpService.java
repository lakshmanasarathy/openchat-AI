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

    // Generate and send OTP
    public void generateAndSendOtp(String email) {

        String otp = String.format("%06d", random.nextInt(1000000));

        // Delete previous OTP
        emailOtpRepository.deleteByEmail(email);

        // Create new OTP
        EmailOtp emailOtp = new EmailOtp();

        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        // Save OTP
        emailOtpRepository.save(emailOtp);

        // Send OTP through email
        emailService.sendOtpEmail(email, otp);
    }

    // Verify OTP
    public String verifyOtp(String email, String otp) {

        // Find OTP by email
        EmailOtp emailOtp = emailOtpRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("OTP not found. Please request a new OTP."));

        // Check OTP expiration
        if (emailOtp.getExpiryTime().isBefore(LocalDateTime.now())) {

            emailOtpRepository.deleteByEmail(email);

            throw new RuntimeException("OTP expired. Please request a new OTP.");
        }

        // Check OTP correctness
        if (!emailOtp.getOtp().equals(otp)) {

            throw new RuntimeException("Incorrect OTP. Please enter the correct OTP.");
        }

        // OTP is correct
        emailOtpRepository.deleteByEmail(email);

        return "Email verified successfully!";
    }
}