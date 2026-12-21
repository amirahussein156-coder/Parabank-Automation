package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

public class BillPayPage extends BasePage {

    private static final By FORM_HEADING = By.cssSelector("#billpayForm h1.title");

    private static final By PAYEE_NAME = By.name("payee.name");
    private static final By ADDRESS = By.name("payee.address.street");
    private static final By CITY = By.name("payee.address.city");
    private static final By STATE = By.name("payee.address.state");
    private static final By ZIP_CODE = By.name("payee.address.zipCode");
    private static final By PHONE = By.name("payee.phoneNumber");
    private static final By ACCOUNT_NUMBER = By.name("payee.accountNumber");
    private static final By VERIFY_ACCOUNT = By.name("verifyAccount");
    private static final By AMOUNT = By.name("amount");
    private static final By FROM_ACCOUNT = By.name("fromAccountId");
    private static final By SEND_PAYMENT = By.cssSelector("#billpayForm input[type='button'][value='Send Payment']");

    private static final By NAME_ERROR = By.id("validationModel-name");
    private static final By ACCOUNT_MISMATCH_ERROR = By.id("validationModel-verifyAccount-mismatch");
    private static final By AMOUNT_ERROR = By.id("validationModel-amount-empty");

    private static final By RESULT_PANEL = By.id("billpayResult");
    private static final By RESULT_HEADING = By.cssSelector("#billpayResult h1.title");
    private static final By FORM_ERRORS = By.cssSelector("#billpayForm span.error");

    public BillPayPage(WebDriver driver) {
        super(driver);
    }

    public BillPayPage waitUntilLoaded() {
        visible(FORM_HEADING);
        wait.until(d -> new Select(d.findElement(FROM_ACCOUNT)).getOptions().size() >= 2);
        return this;
    }

    public BillPayPage fillPayee(String name, String street, String city, String state,
                                 String zipCode, String phone, String accountNumber) {
        type(PAYEE_NAME, name);
        type(ADDRESS, street);
        type(CITY, city);
        type(STATE, state);
        type(ZIP_CODE, zipCode);
        type(PHONE, phone);
        type(ACCOUNT_NUMBER, accountNumber);
        return this;
    }

    public BillPayPage verifyAccountWith(String accountNumber) {
        type(VERIFY_ACCOUNT, accountNumber);
        return this;
    }

    public BillPayPage enterAmount(String amount) {
        type(AMOUNT, amount);
        return this;
    }

    public BillPayPage selectFromAccount(String accountNumber) {
        new Select(visible(FROM_ACCOUNT)).selectByValue(accountNumber);
        return this;
    }

    public BillPayPage selectFromAccountByIndex(int index) {
        new Select(visible(FROM_ACCOUNT)).selectByIndex(index);
        return this;
    }

    public List<String> accountNumbers() {
        return new Select(visible(FROM_ACCOUNT)).getOptions().stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    /**
     * Clicks Send Payment and waits for either the confirmation panel or a
     * field-level validation message. Without this wait the assertion on
     * {@link #isPaymentComplete()} runs before the payment call comes back.
     */
    public BillPayPage sendPayment() {
        click(SEND_PAYMENT);
        wait.until(d -> d.findElements(RESULT_HEADING).stream().anyMatch(WebElement::isDisplayed)
                || d.findElements(FORM_ERRORS).stream().anyMatch(WebElement::isDisplayed));
        return this;
    }

    public boolean isPaymentComplete() {
        return isVisible(RESULT_HEADING);
    }

    public String resultHeading() {
        return text(RESULT_HEADING);
    }

    public String resultText() {
        return text(RESULT_PANEL);
    }

    public String payeeNameValidationError() {
        waitUntilAnyDisplayed(NAME_ERROR);
        return firstDisplayedText(NAME_ERROR);
    }

    public String accountMismatchValidationError() {
        waitUntilAnyDisplayed(ACCOUNT_MISMATCH_ERROR);
        return firstDisplayedText(ACCOUNT_MISMATCH_ERROR);
    }

    public String amountValidationError() {
        waitUntilAnyDisplayed(AMOUNT_ERROR);
        return firstDisplayedText(AMOUNT_ERROR);
    }
}
