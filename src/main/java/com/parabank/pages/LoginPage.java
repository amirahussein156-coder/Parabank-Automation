package com.parabank.pages;

import com.parabank.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.name("username");
    private static final By PASSWORD = By.name("password");
    private static final By LOG_IN_BUTTON = By.cssSelector("#loginPanel input[type='submit']");
    private static final By ERROR_MESSAGE = By.cssSelector("#rightPanel p.error, #leftPanel p.error");
    private static final By REGISTER_LINK = By.cssSelector("#loginPanel a[href^='register.htm']");
    private static final By PANEL_HEADING = By.cssSelector("#leftPanel h2");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(pageUrl("index.htm"));
        visible(USERNAME);
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(USERNAME, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(PASSWORD, password);
        return this;
    }

    /** Submits a login that is expected to succeed and returns the page it lands on. */
    public AccountsOverviewPage submitAndExpectSuccess() {
        click(LOG_IN_BUTTON);
        return new AccountsOverviewPage(driver).waitUntilLoaded();
    }

    /** Submits a login that is expected to be rejected and waits for the error message. */
    public LoginPage submitAndExpectFailure() {
        click(LOG_IN_BUTTON);
        waitUntilAnyDisplayed(ERROR_MESSAGE);
        return this;
    }

    public AccountsOverviewPage loginAs(String username, String password) {
        return enterUsername(username).enterPassword(password).submitAndExpectSuccess();
    }

    public String errorMessage() {
        return firstDisplayedText(ERROR_MESSAGE);
    }

    public boolean isDisplayed() {
        return isVisible(USERNAME) && isVisible(LOG_IN_BUTTON);
    }

    public String heading() {
        return text(PANEL_HEADING);
    }

    public RegisterPage openRegistrationPage() {
        click(REGISTER_LINK);
        return new RegisterPage(driver);
    }

    public static String seededUsername() {
        return Config.get("seeded.username");
    }

    public static String seededPassword() {
        return Config.get("seeded.password");
    }
}
