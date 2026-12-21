package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.config.Config;
import com.parabank.data.TestDataFactory;
import com.parabank.model.Money;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.reporting.ReportManager;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;

public class TransferFundsTest extends BaseTest {

    @Test(description = "A transfer between two of the customer's accounts completes and confirms amount and accounts")
    public void transferBetweenOwnAccounts() {
        AccountsOverviewPage overview = loginAsSeededCustomer();
        TransferFundsPage transfer = overview.openTransferFunds();

        List<String> accounts = transfer.accountNumbers();
        String amount = TestDataFactory.uniqueAmount();
        ReportManager.info("Transferring $" + amount + " from " + accounts.get(0) + " to " + accounts.get(1));

        transfer.selectFromAccount(accounts.get(0))
                .selectToAccount(accounts.get(1))
                .enterAmount(amount)
                .submit();

        Assert.assertTrue(transfer.isTransferComplete(), "The transfer was not confirmed");
        Assert.assertEquals(transfer.resultHeading(), "Transfer Complete!");
        Assert.assertEquals(transfer.resultAmount(), "$" + amount);
        Assert.assertEquals(transfer.resultFromAccount(), accounts.get(0));
        Assert.assertEquals(transfer.resultToAccount(), accounts.get(1));
    }

    @Test(description = "A transfer without an amount is not created and leaves the balance untouched")
    public void transferWithoutAmountCreatesNoTransfer() {
        AccountsOverviewPage overview = loginAsSeededCustomer();
        String fromAccount = overview.accounts().get(0).number();
        BigDecimal balanceBefore = Money.parse(overview.displayedBalanceOf(fromAccount));

        TransferFundsPage transfer = overview.openTransferFunds();
        transfer.selectFromAccount(fromAccount).enterAmount("").submit();

        Assert.assertFalse(transfer.isTransferComplete(),
                "A transfer without an amount must not be confirmed");
        ReportManager.info("The application answered with its internal error page instead of a validation message: "
                + transfer.hasServerError());

        driver.get(Config.get("base.url") + "/overview.htm");
        AccountsOverviewPage afterAttempt = new AccountsOverviewPage(driver).waitUntilLoaded();
        Assert.assertEquals(Money.parse(afterAttempt.displayedBalanceOf(fromAccount)).compareTo(balanceBefore), 0,
                "The balance of account " + fromAccount + " changed even though no valid transfer was made");
    }
}
