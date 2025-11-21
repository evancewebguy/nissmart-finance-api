package com.akellosoftwares.nissmart_finance_api.utils;

import java.security.SecureRandom;

public class AccountNumberGenerator {

    private static final SecureRandom random = new SecureRandom();
    private static final int ACCOUNT_LENGTH = 10;

    private AccountNumberGenerator() {
        // private constructor to prevent instantiation
    }

    /**
     * Generate a random numeric account number of fixed length
     */
    public static String generate() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ACCOUNT_LENGTH; i++) {
            sb.append(random.nextInt(10)); // 0-9
        }
        return sb.toString();
    }
}
