package com.parabank.driver;

import com.parabank.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.Locale;

/**
 * Creates a configured WebDriver per test.
 *
 * <p>There is no {@code driver.manage().window().maximize()} here: on current
 * Chrome builds it throws {@code Runtime.evaluate wasn't found} under a virtual
 * display, and the viewport is set with {@code --window-size} instead. There is
 * also no implicit wait: every wait in this project is explicit and lives in
 * {@code BasePage}.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create() {
        String browser = Config.get("browser").toLowerCase(Locale.ROOT);
        WebDriver driver = switch (browser) {
            case "chrome" -> new ChromeDriver(chromeOptions());
            case "firefox" -> new FirefoxDriver(firefoxOptions());
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Use chrome or firefox.");
        };
        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(Config.getInt("page.load.timeout.seconds")));
        return driver;
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (Config.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1920,1080",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--lang=en-US");
        return options;
    }

    private static FirefoxOptions firefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        if (Config.getBoolean("headless")) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=1920", "--height=1080");
        return options;
    }
}
