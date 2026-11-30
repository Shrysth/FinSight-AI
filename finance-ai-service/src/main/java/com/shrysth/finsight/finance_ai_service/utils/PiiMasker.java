package com.shrysth.finsight.finance_ai_service.utils;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

@Component
public class PiiMasker {

    // Indian PAN Card: 5 uppercase letters, 4 digits, 1 uppercase letter (e.g., ABCDE1234F)
    private static final Pattern PAN_PATTERN =
            Pattern.compile("\\b[A-Z]{5}[0-9]{4}[A-Z]\\b");

    // Aadhaar Number: 12 digits, optionally grouped in 4s with spaces or hyphens (e.g., 1234 5678 9012)
    private static final Pattern AADHAAR_PATTERN =
            Pattern.compile("\\b[2-9][0-9]{3}[\\s-]?[0-9]{4}[\\s-]?[0-9]{4}\\b");

    // Indian Mobile Numbers: Optional +91 or 0 prefix followed by 10 digits starting with 6-9
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("(?:\\+91[\\s-]?|0)?\\b[6-9][0-9]{9}\\b");

    // Email Addresses
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b");

    // UPI IDs (e.g., name@okicici, 9876543210@ybl) — note: runs AFTER email or matches handles without dots in domain
    private static final Pattern UPI_PATTERN =
            Pattern.compile("\\b[A-Za-z0-9._-]+@[a-zA-Z]{2,}\\b");

    // Bank Account Numbers / Card Numbers: 9 to 18 consecutive digits (avoids matching typical INR amounts with decimals)
    private static final Pattern ACCOUNT_OR_CARD_PATTERN =
            Pattern.compile("(?<!\\.)\\b[0-9]{9,18}\\b(?!\\.[0-9]{2})");

    public String maskSensitiveData(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return "";
        }

        String sanitized = rawText;
        sanitized = PAN_PATTERN.matcher(sanitized).replaceAll("[PAN_REDACTED]");
        sanitized = AADHAAR_PATTERN.matcher(sanitized).replaceAll("[AADHAAR_REDACTED]");
        sanitized = EMAIL_PATTERN.matcher(sanitized).replaceAll("[EMAIL_REDACTED]");
        sanitized = UPI_PATTERN.matcher(sanitized).replaceAll("[UPI_REDACTED]");
        sanitized = PHONE_PATTERN.matcher(sanitized).replaceAll("[PHONE_REDACTED]");
        sanitized = ACCOUNT_OR_CARD_PATTERN.matcher(sanitized).replaceAll("[ACCT_REDACTED]");

        return sanitized;
    }
}