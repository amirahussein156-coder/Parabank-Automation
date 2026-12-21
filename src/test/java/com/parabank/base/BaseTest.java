package com.parabank.base;

import com.parabank.driver.DriverFactory;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * One browser per test method, closed in {@link #tearDown()}. No shared static
 * driver, no shared assertion object: nothing one test does can leak into the next.
 */
public abstract class BaseTest {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.create();
        DRIVER.set(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DRIVER.remove();
            driver = null;
        }
    }

    /** The driver of the running test, for the report listener. */
    public static WebDriver currentDriver() {
        return DRIVER.get();
    }

    /** Logs in as the seeded demo customer and returns the page it lands on. */
    protected AccountsOverviewPage loginAsSeededCustomer() {
        return new LoginPage(driver)
                .open()
                .loginAs(LoginPage.seededUsername(), LoginPage.seededPassword());
    }
}
