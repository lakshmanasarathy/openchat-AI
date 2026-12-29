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

        String otp = String.format("%06d", random.nextInt(1000000));

        emailOtpRepository.deleteByEmail(email);

        EmailOtp emailOtp = new EmailOtp();

        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setExpiryTime(LocalDateTime.now().plusMinutes(5));

        emailOtpRepository.save(emailOtp);

        emailService.sendOtpEmail(email, otp);
    }

    public String verifyOtp(String email, String otp) {

        EmailOtp emailOtp = emailOtpRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("OTP not found. Please request a new OTP."));

        if (emailOtp.getExpiryTime().isBefore(LocalDateTime.now())) {

            emailOtpRepository.deleteByEmail(email);

            throw new RuntimeException("OTP expired. Please request a new OTP.");
        }

        if (!emailOtp.getOtp().equals(otp)) {

            throw new RuntimeException("Incorrect OTP. Please enter the correct OTP.");
        }

        emailOtpRepository.deleteByEmail(email);

        return "Email verified successfully!";
    }
}