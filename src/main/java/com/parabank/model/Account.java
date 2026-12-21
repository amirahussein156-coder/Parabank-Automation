package com.parabank.model;

import java.math.BigDecimal;

/**
 * One row of the Accounts Overview table.
 *
 * @param number    the account number as displayed, for example 12345
 * @param balance   the balance, parsed from "$1,234.56"
 * @param available the available amount, parsed the same way; null when the page shows "N/A"
 */
public record Account(String number, BigDecimal balance, BigDecimal available) {

    public boolean hasAvailableAmount() {
        return available != null;
    }
}
