package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.model.Account;
import com.parabank.model.Money;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.TransferFundsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AccountsOverviewTest extends BaseTest {

    @Test(description = "Every account row shows a real account number and a balance that parses as currency")
    public void overviewListsAccountsWithBalances() {
        List<Account> accounts = loginAsSeededCustomer().accounts();

        Assert.assertTrue(accounts.size() >= 2,
                "Expected more than one account for the seeded customer, found " + accounts.size());

        for (Account account : accounts) {
            Assert.assertTrue(account.number().matches("\\d{4,}"),
                    "Account number is not a plain number: '" + account.number() + "'");
            Assert.assertNotNull(account.balance(),
                    "Balance of account " + account.number() + " is not a currency amount");
        }

        Set<String> distinctNumbers = accounts.stream().map(Account::number).collect(Collectors.toSet());
        Assert.assertEquals(distinctNumbers.size(), accounts.size(),
                "The overview lists the same account more than once");
    }

    @Test(description = "An account row opens the detail page for the same account and the same balance")
    public void accountRowOpensMatchingDetailPage() {
        AccountsOverviewPage overview = loginAsSeededCustomer();
        Account listed = overview.accounts().get(0);

        AccountDetailsPage details = overview.openAccount(listed.number());

        Assert.assertEquals(details.accountNumber(), listed.number());
        Assert.assertEquals(Money.parse(details.balance()), listed.balance(),
                "The detail page shows a different balance than the overview row");
        Assert.assertFalse(details.activityRows().isEmpty(),
                "Expected the account activity table to hold at least one transaction");
    }

    @Test(description = "The Total row at the bottom of the overview adds up the listed balances")
    public void totalRowEqualsTheSumOfBalances() {
        AccountsOverviewPage overview = loginAsSeededCustomer();

        BigDecimal sum = overview.accounts().stream()
                .map(Account::balance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Assert.assertEquals(overview.totalBalance().compareTo(sum), 0,
                "The Total row shows " + overview.totalBalance() + " but the balances add up to " + sum);
    }

    @Test(description = "The overview and the transfer page list exactly the same accounts")
    public void overviewAndTransferPageListTheSameAccounts() {
        AccountsOverviewPage overview = loginAsSeededCustomer();
        List<String> onOverview = overview.accounts().stream()
                .map(Account::number).sorted().toList();

        TransferFundsPage transfer = overview.openTransferFunds();
        List<String> onTransferPage = transfer.accountNumbers().stream().sorted().toList();

        Assert.assertEquals(onTransferPage, onOverview,
                "The transfer page offers a different set of accounts than the overview");
    }
}
