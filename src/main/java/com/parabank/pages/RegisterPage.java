package com.parabank.pages;

import com.parabank.model.Customer;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {

    private static final By FIRST_NAME = By.id("customer.firstName");
    private static final By LAST_NAME = By.id("customer.lastName");
    private static final By ADDRESS = By.id("customer.address.street");
    private static final By CITY = By.id("customer.address.city");
    private static final By STATE = By.id("customer.address.state");
    private static final By ZIP_CODE = By.id("customer.address.zipCode");
    private static final By PHONE = By.id("customer.phoneNumber");
    private static final By SSN = By.id("customer.ssn");
    private static final By USERNAME = By.id("customer.username");
    private static final By PASSWORD = By.id("customer.password");
    private static final By CONFIRM_PASSWORD = By.id("repeatedPassword");
    private static final By REGISTER_BUTTON = By.cssSelector("#customerForm input[type='submit']");

    private static final By PAGE_HEADING = By.cssSelector("#rightPanel h1.title");
    private static final By USERNAME_ERROR = By.id("customer.username.errors");
    private static final By PASSWORD_ERROR = By.id("customer.password.errors");
    private static final By CONFIRM_PASSWORD_ERROR = By.id("repeatedPassword.errors");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage waitUntilLoaded() {
        visible(FIRST_NAME);
        return this;
    }

    public RegisterPage fillForm(Customer customer) {
        type(FIRST_NAME, customer.firstName());
        type(LAST_NAME, customer.lastName());
        type(ADDRESS, customer.address());
        type(CITY, customer.city());
        type(STATE, customer.state());
        type(ZIP_CODE, customer.zipCode());
        type(PHONE, customer.phone());
        type(SSN, customer.ssn());
        type(USERNAME, customer.username());
        type(PASSWORD, customer.password());
        type(CONFIRM_PASSWORD, customer.confirmPassword());
        return this;
    }

    public RegisterPage submit() {
        click(REGISTER_BUTTON);
        return this;
    }

    /** Waits for a field-level validation error and returns its text. */
    public String submitAndExpectError(By errorLocator) {
        click(REGISTER_BUTTON);
        waitUntilAnyDisplayed(errorLocator);
        return firstDisplayedText(errorLocator);
    }

    public String submitAndExpectUsernameError() {
        return submitAndExpectError(USERNAME_ERROR);
    }

    public String submitAndExpectPasswordError() {
        return submitAndExpectError(PASSWORD_ERROR);
    }

    public String submitAndExpectConfirmPasswordError() {
        return submitAndExpectError(CONFIRM_PASSWORD_ERROR);
    }

    public String heading() {
        return text(PAGE_HEADING);
    }

    /** The username the customer is logged in as, read from the left-hand panel. */
    public String loggedInAs() {
        return text(By.cssSelector("#leftPanel p.smallText"));
    }

    public AccountsOverviewPage goToAccountsOverview() {
        openMenu("Accounts Overview");
        return new AccountsOverviewPage(driver).waitUntilLoaded();
    }
}
