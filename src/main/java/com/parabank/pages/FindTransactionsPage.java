package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

public class FindTransactionsPage extends BasePage {

    private static final By FORM_HEADING = By.cssSelector("#formContainer h1.title");
    private static final By ACCOUNT = By.id("accountId");

    private static final By AMOUNT = By.id("amount");
    private static final By FIND_BY_AMOUNT = By.id("findByAmount");
    private static final By AMOUNT_ERROR = By.id("amountError");

    private static final By FROM_DATE = By.id("fromDate");
    private static final By TO_DATE = By.id("toDate");
    private static final By FIND_BY_DATE_RANGE = By.id("findByDateRange");
    private static final By DATE_RANGE_ERROR = By.id("dateRangeError");

    private static final By RESULT_CONTAINER = By.id("resultContainer");
    private static final By RESULT_ROWS = By.cssSelector("#transactionBody tr");

    public FindTransactionsPage(WebDriver driver) {
        super(driver);
    }

    public FindTransactionsPage waitUntilLoaded() {
        visible(FORM_HEADING);
        wait.until(d -> new Select(d.findElement(ACCOUNT)).getOptions().size() >= 1);
        return this;
    }

    public List<String> accountNumbers() {
        return new Select(visible(ACCOUNT)).getOptions().stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    public FindTransactionsPage selectAccount(String accountNumber) {
        new Select(visible(ACCOUNT)).selectByValue(accountNumber);
        return this;
    }

    public FindTransactionsPage findByAmount(String amount) {
        type(AMOUNT, amount);
        click(FIND_BY_AMOUNT);
        wait.until(d -> d.findElements(RESULT_CONTAINER).stream().anyMatch(WebElement::isDisplayed)
                || !firstDisplayedText(AMOUNT_ERROR).isEmpty());
        return this;
    }

    public FindTransactionsPage findByDateRange(String fromDate, String toDate) {
        type(FROM_DATE, fromDate);
        type(TO_DATE, toDate);
        click(FIND_BY_DATE_RANGE);
        wait.until(d -> d.findElements(RESULT_CONTAINER).stream().anyMatch(WebElement::isDisplayed)
                || !firstDisplayedText(DATE_RANGE_ERROR).isEmpty());
        return this;
    }

    public boolean isResultTableDisplayed() {
        return isVisible(RESULT_CONTAINER);
    }

    public String validationError() {
        String amountError = firstDisplayedText(AMOUNT_ERROR);
        return amountError.isEmpty() ? firstDisplayedText(DATE_RANGE_ERROR) : amountError;
    }

    public List<List<String>> resultRows() {
        List<List<String>> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(RESULT_ROWS)) {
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
