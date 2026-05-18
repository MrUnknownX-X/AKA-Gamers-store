package com.gamestore.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OTPService {
    private static OTPService instance;
    private final Map<String, OTPEntry> otpCache = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();
    
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESEND_COOLDOWN_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 3;

    private OTPService() {}

    public static synchronized OTPService getInstance() {
        if (instance == null) {
            instance = new OTPService();
        }
        return instance;
    }

    public String generateOTP(String email) {
        // Invalidate previous OTP if exists
        otpCache.remove(email);

        String otp = String.format("%06d", random.nextInt(1000000));
        otpCache.put(email, new OTPEntry(otp, LocalDateTime.now()));
        return otp;
    }

    public boolean verifyOTP(String email, String otp) {
        OTPEntry entry = otpCache.get(email);
        if (entry == null) return false;

        if (entry.isExpired() || entry.getAttempts() >= MAX_ATTEMPTS) {
            otpCache.remove(email);
            return false;
        }

        if (entry.getOtp().equals(otp)) {
            otpCache.remove(email); // One-time use
            return true;
        } else {
            entry.incrementAttempts();
            return false;
        }
    }

    public boolean canResend(String email) {
        OTPEntry entry = otpCache.get(email);
        if (entry == null) return true;
        return entry.getCreatedAt().plusSeconds(RESEND_COOLDOWN_SECONDS).isBefore(LocalDateTime.now());
    }

    public long getResendWaitTime(String email) {
        OTPEntry entry = otpCache.get(email);
        if (entry == null) return 0;
        long secondsPassed = java.time.Duration.between(entry.getCreatedAt(), LocalDateTime.now()).getSeconds();
        return Math.max(0, RESEND_COOLDOWN_SECONDS - secondsPassed);
    }

    private static class OTPEntry {
        private final String otp;
        private final LocalDateTime createdAt;
        private int attempts = 0;

        public OTPEntry(String otp, LocalDateTime createdAt) {
            this.otp = otp;
            this.createdAt = createdAt;
        }

        public String getOtp() { return otp; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public int getAttempts() { return attempts; }
        public void incrementAttempts() { attempts++; }
        public boolean isExpired() {
            return createdAt.plusMinutes(OTP_EXPIRY_MINUTES).isBefore(LocalDateTime.now());
        }
    }
}
