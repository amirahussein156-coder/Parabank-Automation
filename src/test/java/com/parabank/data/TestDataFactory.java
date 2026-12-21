package com.parabank.data;

import com.parabank.model.Customer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds fresh test data for every run.
 *
 * <p>The previous version of this suite hard-coded the username {@code user2}, so
 * the registration test passed once and failed on every run afterwards. Nothing
 * here is reused between runs.
 */
public final class TestDataFactory {

    private static final DateTimeFormatter PARABANK_DATE = DateTimeFormatter.ofPattern("MM-dd-yyyy");

    private TestDataFactory() {
    }

    public static Customer uniqueCustomer() {
        return customerWith(uniqueUsername(), "Aa!12345");
    }

    public static Customer customerWithUsername(String username) {
        return customerWith(username, "Aa!12345");
    }

    public static Customer customerWithMismatchedPasswords() {
        return new Customer(
                "Layla", "Hassan", "12 Nile Street", "Cairo", "Cairo", "11511",
                "01000000000", uniqueSsn(), uniqueUsername(), "Aa!12345", "Aa!54321");
    }

    private static Customer customerWith(String username, String password) {
        return new Customer(
                "Layla", "Hassan", "12 Nile Street", "Cairo", "Cairo", "11511",
                "01000000000", uniqueSsn(), username, password, password);
    }

    public static String uniqueUsername() {
        long seconds = System.currentTimeMillis() / 1000 % 1_000_000;
        int suffix = ThreadLocalRandom.current().nextInt(100, 999);
        return "qa" + seconds + suffix;
    }

    private static String uniqueSsn() {
        return String.valueOf(100_000_000 + ThreadLocalRandom.current().nextInt(800_000_000));
    }

    /** A small amount with two decimals, used to find the transfer again afterwards. */
    public static String uniqueAmount() {
        return "1." + ThreadLocalRandom.current().nextInt(10, 99);
    }

    public static String today() {
        return LocalDate.now().format(PARABANK_DATE);
    }

    public static String firstDayOfLastYear() {
        return LocalDate.now().minusYears(1).withDayOfYear(1).format(PARABANK_DATE);
    }
}
