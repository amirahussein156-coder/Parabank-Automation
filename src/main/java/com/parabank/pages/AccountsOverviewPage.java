package com.parabank.pages;

import com.parabank.model.Account;
import com.parabank.model.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class AccountsOverviewPage extends BasePage {

    private static final By HEADING = By.cssSelector("#rightPanel h1.title");
    private static final By WELCOME = By.cssSelector("#leftPanel p.smallText");
    private static final By ACCOUNT_ROWS = By.cssSelector("#accountTable tbody tr");
    private static final By TOTAL_ROW_BALANCE = By.cssSelector("#accountTable tbody tr:last-child td:nth-child(2)");

    public AccountsOverviewPage(WebDriver driver) {
        super(driver);
    }

    /**
     * The table is filled by JavaScript after the page loads, so waiting for the
     * heading alone would be a race. This waits for the rows themselves.
     */
    public AccountsOverviewPage waitUntilLoaded() {
        visible(HEADING);
        wait.until(d -> !d.findElements(ACCOUNT_ROWS).isEmpty());
        return this;
    }

    public String heading() {
        return text(HEADING);
    }

    public String welcomeText() {
        return text(WELCOME);
    }

    public int accountCount() {
        return accounts().size();
    }

    /** The value of the Total row at the bottom of the table. */
    public java.math.BigDecimal totalBalance() {
        return Money.parse(text(TOTAL_ROW_BALANCE));
    }

    /** The heading as it is right now, without waiting for the overview to load. */
    public String headingOrEmpty() {
        return firstDisplayedText(HEADING);
    }

    /**
     * The account rows only. The table ends with a Total row that has no account
     * link, so it is skipped here and read by {@link #totalBalance()} instead.
     */
    public List<Account> accounts() {
        List<Account> accounts = new ArrayList<>();
        for (WebElement row : driver.findElements(ACCOUNT_ROWS)) {
            if (row.findElements(By.tagName("a")).isEmpty()) {
                continue;
            }
            List<WebElement> cells = row.findElements(By.tagName("td"));
            String number = cells.get(0).getText().trim();
            String balance = cells.get(1).getText().trim();
            String available = cells.size() > 2 ? cells.get(2).getText().trim() : "";
            accounts.add(new Account(number, Money.parseOrNull(balance), Money.parseOrNull(available)));
        }
        return accounts;
    }

    public String displayedBalanceOf(String accountNumber) {
        return driver.findElements(ACCOUNT_ROWS).stream()
                .filter(row -> !row.findElements(By.tagName("a")).isEmpty())
                .filter(row -> row.findElements(By.tagName("td")).get(0).getText().trim().equals(accountNumber))
                .map(row -> row.findElements(By.tagName("td")).get(1).getText().trim())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Account " + accountNumber + " is not listed on the overview"));
    }

    public AccountDetailsPage openAccount(String accountNumber) {
        click(By.linkText(accountNumber));
        return new AccountDetailsPage(driver).waitUntilLoaded();
    }

    public TransferFundsPage openTransferFunds() {
        openMenu("Transfer Funds");
        return new TransferFundsPage(driver).waitUntilLoaded();
    }

    public BillPayPage openBillPay() {
        openMenu("Bill Pay");
        return new BillPayPage(driver).waitUntilLoaded();
    }

    public FindTransactionsPage openFindTransactions() {
        openMenu("Find Transactions");
        return new FindTransactionsPage(driver).waitUntilLoaded();
    }

    public LoginPage logOut() {
        openMenu("Log Out");
        return new LoginPage(driver);
    }
}
