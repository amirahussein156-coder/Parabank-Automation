package com.parabank.model;

import java.math.BigDecimal;

/**
 * Parses the currency strings ParaBank renders, for example "$1,234.56" or "$0.00".
 */
public final class Money {

    private Money() {
    }

    public static BigDecimal parse(String displayed) {
        BigDecimal value = parseOrNull(displayed);
        if (value == null) {
            throw new IllegalArgumentException("Not a currency amount: '" + displayed + "'");
        }
        return value;
    }

    public static BigDecimal parseOrNull(String displayed) {
        if (displayed == null) {
            return null;
        }
        String cleaned = displayed.trim()
                .replace("$", "")
                .replace(",", "")
                .replace("\u00A0", "");
        if (cleaned.isEmpty() || cleaned.equalsIgnoreCase("N/A")) {
            return null;
        }
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
