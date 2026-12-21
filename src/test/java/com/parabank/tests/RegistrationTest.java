package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.data.TestDataFactory;
import com.parabank.model.Customer;
import com.parabank.pages.LoginPage;
import com.parabank.pages.RegisterPage;
import com.parabank.reporting.ReportManager;
import org.testng.Assert;
import org.testng.annotations.Test;

public class RegistrationTest extends BaseTest {

    @Test(description = "A new customer registers with fresh data and is logged in straight away")
    public void registerNewCustomer() {
        Customer customer = TestDataFactory.uniqueCustomer();
        ReportManager.info("Registering a new customer with username " + customer.username());

        RegisterPage register = new LoginPage(driver)
                .open()
                .openRegistrationPage()
                .waitUntilLoaded();

        String heading = register.fillForm(customer).submit().heading();

        Assert.assertTrue(heading.contains(customer.username()),
                "Expected the welcome heading to name the new customer, got: " + heading);
    }

    @Test(description = "A confirmation password that does not match is rejected")
    public void registerWithMismatchedPasswords() {
        Customer customer = TestDataFactory.customerWithMismatchedPasswords();

        RegisterPage register = new LoginPage(driver)
                .open()
                .openRegistrationPage()
                .waitUntilLoaded();

        String error = register.fillForm(customer).submitAndExpectConfirmPasswordError();

        Assert.assertEquals(error, "Passwords did not match.");
    }

    @Test(description = "A username that is already taken is rejected")
    public void registerWithExistingUsername() {
        Customer customer = TestDataFactory.customerWithUsername(LoginPage.seededUsername());

        RegisterPage register = new LoginPage(driver)
                .open()
                .openRegistrationPage()
                .waitUntilLoaded();

        String error = register.fillForm(customer).submitAndExpectUsernameError();

        Assert.assertEquals(error, "This username already exists.");
    }
}
