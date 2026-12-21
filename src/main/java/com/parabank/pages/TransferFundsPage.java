package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class TransferFundsPage extends BasePage {

    private static final By FORM_HEADING = By.cssSelector("#showForm h1.title");
    private static final By AMOUNT = By.id("amount");
    private static final By FROM_ACCOUNT = By.id("fromAccountId");
    private static final By TO_ACCOUNT = By.id("toAccountId");
    private static final By TRANSFER_BUTTON = By.cssSelector("#transferForm input[type='submit']");
    private static final By FORM_ERRORS = By.cssSelector("#showForm p.error");

    private static final By RESULT_PANEL = By.id("showResult");
    private static final By RESULT_HEADING = By.cssSelector("#showResult h1.title");
    private static final By RESULT_AMOUNT = By.id("amountResult");
    private static final By RESULT_FROM_ACCOUNT = By.id("fromAccountIdResult");
    private static final By RESULT_TO_ACCOUNT = By.id("toAccountIdResult");
    private static final By SERVER_ERROR = By.cssSelector("#showError h1.title");

    public TransferFundsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * The two account drop-downs are filled by an AJAX call after the form renders,
     * so the page is only ready once both of them hold the customer's accounts.
     */
    public TransferFundsPage waitUntilLoaded() {
        visible(FORM_HEADING);
        wait.until(d -> new Select(d.findElement(FROM_ACCOUNT)).getOptions().size() >= 2);
        wait.until(d -> new Select(d.findElement(TO_ACCOUNT)).getOptions().size() >= 2);
        return this;
    }

    public List<String> accountNumbers() {
        return new Select(visible(FROM_ACCOUNT)).getOptions().stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    public TransferFundsPage selectFromAccount(String accountNumber) {
        new Select(visible(FROM_ACCOUNT)).selectByValue(accountNumber);
        return this;
    }

    public TransferFundsPage selectToAccount(String accountNumber) {
        new Select(visible(TO_ACCOUNT)).selectByValue(accountNumber);
        return this;
    }

    public TransferFundsPage selectFromAccountByIndex(int index) {
        new Select(visible(FROM_ACCOUNT)).selectByIndex(index);
        return this;
    }

    public TransferFundsPage selectToAccountByIndex(int index) {
        new Select(visible(TO_ACCOUNT)).selectByIndex(index);
        return this;
    }

    public String selectedFromAccount() {
        return new Select(visible(FROM_ACCOUNT)).getFirstSelectedOption().getText().trim();
    }

    public TransferFundsPage enterAmount(String amount) {
        type(AMOUNT, amount);
        return this;
    }

    /**
     * Clicks Transfer and waits for one of the three possible outcomes: the
     * confirmation panel, a field-level validation message, or the application's
     * own error page.
     */
    public TransferFundsPage submit() {
        click(TRANSFER_BUTTON);
        wait.until(d -> anyDisplayed(d, RESULT_PANEL)
                || anyDisplayed(d, FORM_ERRORS)
                || anyDisplayed(d, SERVER_ERROR));
        return this;
    }

    private static boolean anyDisplayed(WebDriver driver, By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    /** True when the application answered with its internal error page instead of a confirmation. */
    public boolean hasServerError() {
        return isVisible(SERVER_ERROR);
    }

    public boolean isTransferComplete() {
        return isVisible(RESULT_HEADING);
    }

    public String resultHeading() {
        return text(RESULT_HEADING);
    }

    public String resultAmount() {
        return text(RESULT_AMOUNT);
    }

    public String resultFromAccount() {
        return text(RESULT_FROM_ACCOUNT);
    }

    public String resultToAccount() {
        return text(RESULT_TO_ACCOUNT);
    }

    public String validationError() {
        return firstDisplayedText(FORM_ERRORS);
    }

    public FindTransactionsPage openFindTransactions() {
        openMenu("Find Transactions");
        return new FindTransactionsPage(driver).waitUntilLoaded();
    }
}
