package com.openchat.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.openchat.entity.EmailOtp;

public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {

    Optional<EmailOtp> findByEmail(String email);

    void deleteByEmail(String email);
}