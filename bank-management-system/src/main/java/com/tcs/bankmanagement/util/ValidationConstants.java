package com.tcs.bankmanagement.util;

import java.math.BigDecimal;

public final class ValidationConstants {

    private ValidationConstants() {
    }

    /** Minimum amount a customer may withdraw in a single transaction. */
    public static final BigDecimal MIN_WITHDRAWAL_AMOUNT = new BigDecimal("1000");

    /** An account's balance must never drop below this amount after a withdrawal or transfer. */
    public static final BigDecimal MIN_BALANCE_AFTER_TRANSACTION = new BigDecimal("500");
}
