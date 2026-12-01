package com.openchat.service;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.openchat.dto.RegisterRequest;
import com.openchat.entity.EmailOtp;
import com.openchat.entity.User;
import com.openchat.repository.EmailOtpRepository;
import com.openchat.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailOtpRepository emailOtpRepository;
    private final EmailService emailService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailOtpRepository emailOtpRepository,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailOtpRepository = emailOtpRepository;
        this.emailService = emailService;
    }

    // Register User
    public String registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole("USER");
        user.setEmailVerified(false);

        userRepository.save(user);

        // Generate 6-digit OTP
        String otp = String.format(
                "%06d",
                new Random().nextInt(1000000)
        );

        // Save OTP in database
        EmailOtp emailOtp = new EmailOtp();

        emailOtp.setEmail(request.getEmail());
        emailOtp.setOtp(otp);
        emailOtp.setExpiryTime(
                LocalDateTime.now().plusMinutes(5)
        );

        emailOtpRepository.deleteByEmail(request.getEmail());
        emailOtpRepository.save(emailOtp);

        // Send OTP email
        emailService.sendOtpEmail(
                request.getEmail(),
                otp
        );

        return "User registered successfully. OTP sent to your email.";
    }

    // Verify OTP
    public String verifyOtp(String email, String otp) {

        EmailOtp emailOtp = emailOtpRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("OTP not found")
                );

        if (!emailOtp.getOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (emailOtp.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        User user = getUserByEmail(email);

        user.setEmailVerified(true);

        userRepository.save(user);

        emailOtpRepository.deleteByEmail(email);

        return "Email verified successfully!";
    }

    // Resend OTP
    public String resendOtp(String email) {

        User user = getUserByEmail(email);

        if (user.isEmailVerified()) {
            throw new RuntimeException("Email already verified");
        }

        String otp = String.format(
                "%06d",
                new Random().nextInt(1000000)
        );

        EmailOtp emailOtp = new EmailOtp();

        emailOtp.setEmail(email);
        emailOtp.setOtp(otp);
        emailOtp.setExpiryTime(
                LocalDateTime.now().plusMinutes(5)
        );

        emailOtpRepository.deleteByEmail(email);
        emailOtpRepository.save(emailOtp);

        emailService.sendOtpEmail(email, otp);

        return "New OTP sent successfully!";
    }

    // Get User by Email
    public User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );
    }
}