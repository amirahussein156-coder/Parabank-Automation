package com.parabank.tests;

import com.parabank.base.BaseTest;
import com.parabank.pages.BillPayPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BillPayTest extends BaseTest {

    private static final String PAYEE_NAME = "Cairo Electricity";
    private static final String PAYEE_ACCOUNT = "12345";

    private BillPayPage openBillPay() {
        return loginAsSeededCustomer().openBillPay();
    }

    @Test(description = "A bill payment completes and confirms the payee, the amount and the source account")
    public void payBill() {
        BillPayPage billPay = openBillPay();
        String sourceAccount = billPay.accountNumbers().get(0);

        billPay.fillPayee(PAYEE_NAME, "12 Nile Street", "Cairo", "Cairo", "11511", "01000000000", PAYEE_ACCOUNT)
                .verifyAccountWith(PAYEE_ACCOUNT)
                .enterAmount("5.00")
                .selectFromAccount(sourceAccount)
                .sendPayment();

        Assert.assertTrue(billPay.isPaymentComplete(), "The bill payment was not confirmed");
        Assert.assertTrue(billPay.resultHeading().contains("Bill Payment Complete"),
                "Unexpected confirmation heading: " + billPay.resultHeading());

        String confirmation = billPay.resultText();
        Assert.assertTrue(confirmation.contains(PAYEE_NAME),
                "The confirmation does not name the payee: " + confirmation);
        Assert.assertTrue(confirmation.contains("$5.00"),
                "The confirmation does not show the amount: " + confirmation);
        Assert.assertTrue(confirmation.contains(sourceAccount),
                "The confirmation does not show the source account: " + confirmation);
    }

    @Test(description = "A bill payment without a payee name is rejected")
    public void payBillWithoutPayeeName() {
        BillPayPage billPay = openBillPay();

        billPay.fillPayee("", "12 Nile Street", "Cairo", "Cairo", "11511", "01000000000", PAYEE_ACCOUNT)
                .verifyAccountWith(PAYEE_ACCOUNT)
                .enterAmount("5.00")
                .selectFromAccountByIndex(0)
                .sendPayment();

        Assert.assertEquals(billPay.payeeNameValidationError(), "Payee name is required.");
        Assert.assertFalse(billPay.isPaymentComplete(),
                "A payment without a payee name must not be confirmed");
    }

    @Test(description = "A bill payment whose two account numbers differ is rejected")
    public void payBillWithMismatchedAccountNumbers() {
        BillPayPage billPay = openBillPay();

        billPay.fillPayee(PAYEE_NAME, "12 Nile Street", "Cairo", "Cairo", "11511", "01000000000", PAYEE_ACCOUNT)
                .verifyAccountWith("54321")
                .enterAmount("5.00")
                .selectFromAccountByIndex(0)
                .sendPayment();

        Assert.assertEquals(billPay.accountMismatchValidationError(), "The account numbers do not match.");
        Assert.assertFalse(billPay.isPaymentComplete());
    }
}
