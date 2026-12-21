package com.parabank.pages;

import com.parabank.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Every page object extends this. It owns the explicit waits, so no page object
 * needs a Thread.sleep or an implicit wait.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(
                driver,
                Duration.ofSeconds(Config.getInt("explicit.wait.seconds")),
                Duration.ofMillis(Config.getInt("explicit.wait.poll.millis")));
    }

    /** Full URL for a page of the application, for example pageUrl("overview.htm"). */
    protected String pageUrl(String path) {
        return Config.get("base.url") + "/" + path;
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected List<WebElement> visibleAll(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String value) {
        WebElement element = visible(locator);
        element.clear();
        if (value != null && !value.isEmpty()) {
            element.sendKeys(value);
        }
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected String attribute(By locator, String name) {
        return visible(locator).getAttribute(name);
    }

    protected boolean isVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    /** Text of the first displayed element matching the locator, or an empty string. */
    protected String firstDisplayedText(By locator) {
        return driver.findElements(locator).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .map(String::trim)
                .findFirst()
                .orElse("");
    }

    protected void waitUntilAnyDisplayed(By locator) {
        wait.until(d -> d.findElements(locator).stream().anyMatch(WebElement::isDisplayed));
    }

    protected void waitForUrlContaining(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    /** Clicks a link in the logged-in left-hand menu, for example "Transfer Funds". */
    protected void openMenu(String linkText) {
        click(By.xpath("//div[@id='leftPanel']//a[normalize-space()='" + linkText + "']"));
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String pageTitle() {
        return driver.getTitle();
    }
}
