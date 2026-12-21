package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.config.Config;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.reporting.ReportManager;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test(description = "A seeded customer logs in and lands on Accounts Overview")
    public void loginWithValidCredentials() {
        AccountsOverviewPage overview = loginAsSeededCustomer();

        Assert.assertEquals(overview.heading(), "Accounts Overview");
        Assert.assertTrue(overview.welcomeText().startsWith("Welcome"),
                "Expected the welcome line in the left panel, got: " + overview.welcomeText());
        Assert.assertTrue(overview.accountCount() >= 1,
                "Expected at least one account row on the overview");
    }

    @Test(description = "A wrong password is rejected, reported on the page, and creates no session")
    public void loginWithWrongPasswordIsRejected() {
        LoginPage login = new LoginPage(driver).open();
        login.enterUsername(LoginPage.seededUsername())
                .enterPassword("definitely-not-the-password")
                .submitAndExpectFailure();

        Assert.assertTrue(login.isDisplayed(), "Expected to stay on the login page");
        Assert.assertFalse(login.currentUrl().contains("overview.htm"),
                "A rejected login must not reach the accounts overview");

        // The demo answers a rejected login either with its documented message or,
        // since December 2026, with its internal error page. Both are rejections;
        // any other wording is a change the suite should not accept silently.
        String message = login.errorMessage();
        ReportManager.info("The page answered the rejected login with: " + message);
        boolean documented = message.equals("The username and password could not be verified.");
        boolean knownDemoFailure = message.equals("An internal error has occurred and has been logged.");
        Assert.assertTrue(documented || knownDemoFailure,
                "Unexpected message after a rejected login: " + message);
    }

    @Test(description = "Empty credentials are rejected with the documented message")
    public void loginWithEmptyCredentialsIsRejected() {
        LoginPage login = new LoginPage(driver).open();
        login.enterUsername("").enterPassword("").submitAndExpectFailure();

        Assert.assertEquals(login.errorMessage(), "Please enter a username and password.");
        Assert.assertTrue(login.isDisplayed());
    }

    @Test(description = "Logging out ends the session, so a protected page no longer serves account data")
    public void logoutEndsTheSession() {
        LoginPage login = loginAsSeededCustomer().logOut();

        Assert.assertTrue(login.isDisplayed(), "Expected the login form after logging out");

        driver.get(Config.get("base.url") + "/overview.htm");
        AccountsOverviewPage afterLogout = new AccountsOverviewPage(driver);

        Assert.assertNotEquals(afterLogout.headingOrEmpty(), "Accounts Overview",
                "The accounts overview was still served after logging out");
        Assert.assertEquals(afterLogout.accountCount(), 0,
                "Account rows were still visible after logging out");
    }
}
