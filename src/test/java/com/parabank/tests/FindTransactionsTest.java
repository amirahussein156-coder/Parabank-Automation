package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.data.TestDataFactory;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.FindTransactionsPage;
import com.parabank.pages.TransferFundsPage;
import com.parabank.reporting.ReportManager;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class FindTransactionsTest extends BaseTest {

    @Test(description = "A transfer just made can be found again by its exact amount")
    public void findsTheTransferJustMadeByAmount() {
        AccountsOverviewPage overview = loginAsSeededCustomer();
        TransferFundsPage transfer = overview.openTransferFunds();

        String fromAccount = transfer.accountNumbers().get(0);
        String toAccount = transfer.accountNumbers().get(1);
        String amount = TestDataFactory.uniqueAmount();
        ReportManager.info("Transferring $" + amount + " from " + fromAccount + " to " + toAccount);

        transfer.selectFromAccount(fromAccount)
                .selectToAccount(toAccount)
                .enterAmount(amount)
                .submit();
        Assert.assertTrue(transfer.isTransferComplete(), "Could not set up the transfer to search for");

        FindTransactionsPage find = transfer.openFindTransactions().selectAccount(fromAccount);
        find.findByAmount(amount);

        Assert.assertTrue(find.isResultTableDisplayed(), "The result table was not shown");
        List<List<String>> rows = find.resultRows();
        Assert.assertFalse(rows.isEmpty(), "No transaction found for amount " + amount);

        boolean debitMatches = rows.stream()
                .anyMatch(row -> row.size() > 2 && row.get(2).contains(amount));
        Assert.assertTrue(debitMatches,
                "None of the " + rows.size() + " result rows shows a debit of " + amount + ": " + rows);
    }

    @Test(description = "Searching a date range returns the transactions in that range")
    public void findsTransactionsByDateRange() {
        AccountsOverviewPage overview = loginAsSeededCustomer();
        String account = overview.accounts().get(0).number();

        FindTransactionsPage find = overview.openFindTransactions().selectAccount(account);
        find.findByDateRange(TestDataFactory.firstDayOfLastYear(), TestDataFactory.today());

        Assert.assertTrue(find.isResultTableDisplayed(), "The result table was not shown");
        Assert.assertFalse(find.resultRows().isEmpty(),
                "Expected at least one transaction for account " + account + " in the last year");
    }
}
