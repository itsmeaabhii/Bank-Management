package com.tcs.bankmanagement.util;

import com.tcs.bankmanagement.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Generates a random 12-digit account number and checks it against the database
 * for uniqueness before handing it back — retries on the rare collision instead
 * of trusting randomness alone.
 */
@Component
@RequiredArgsConstructor
public class AccountNumberGenerator {

    private static final int LENGTH = 12;
    private static final int MAX_ATTEMPTS = 20;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;

    public String generate() {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String candidate = randomDigits(LENGTH);
            if (!accountRepository.existsByAccountNumber(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException(
                "Could not generate a unique account number after " + MAX_ATTEMPTS + " attempts");
    }

    private String randomDigits(int length) {
        StringBuilder sb = new StringBuilder(length);
        sb.append(1 + RANDOM.nextInt(9)); // first digit non-zero
        for (int i = 1; i < length; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
