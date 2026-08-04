package com.tcs.bankmanagement.util;

public final class BankConstants {

    private BankConstants() {
    }

    /**
     * This system models a single branch, so every account gets the same IFSC code.
     * Change this one value if that ever needs to differ.
     */
    public static final String IFSC_CODE = "TCSB0001234";
}
