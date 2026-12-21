package com.parabank.model;

/**
 * Registration form data. The confirm field is separate so a test can post a
 * confirmation that does not match the password on purpose.
 */
public record Customer(
        String firstName,
        String lastName,
        String address,
        String city,
        String state,
        String zipCode,
        String phone,
        String ssn,
        String username,
        String password,
        String confirmPassword) {
}
