package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class AccountDetailsPage extends BasePage {

    private static final By DETAILS_PANEL = By.id("accountDetails");
    private static final By ACCOUNT_NUMBER = By.id("accountId");
    private static final By ACCOUNT_TYPE = By.id("accountType");
    private static final By BALANCE = By.id("balance");
    private static final By AVAILABLE = By.id("availableBalance");
    private static final By ACTIVITY_ROWS = By.cssSelector("#accountActivity table tbody tr");

    public AccountDetailsPage(WebDriver driver) {
        super(driver);
    }

    public AccountDetailsPage waitUntilLoaded() {
        wait.until(d -> d.findElements(DETAILS_PANEL).stream().anyMatch(WebElement::isDisplayed));
        wait.until(d -> !d.findElement(ACCOUNT_NUMBER).getText().isBlank());
        return this;
    }

    public String accountNumber() {
        return text(ACCOUNT_NUMBER);
    }

    public String accountType() {
        return text(ACCOUNT_TYPE);
    }

    public String balance() {
        return text(BALANCE);
    }

    public String availableBalance() {
        return text(AVAILABLE);
    }

    public List<List<String>> activityRows() {
        List<List<String>> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(ACTIVITY_ROWS)) {
            List<String> cells = new ArrayList<>();
            for (WebElement cell : row.findElements(By.tagName("td"))) {
                cells.add(cell.getText().trim());
            }
            if (!cells.isEmpty()) {
                rows.add(cells);
            }
        }
        return rows;
    }
}
