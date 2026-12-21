package com.parabank.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.markuputils.ExtentColor;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.parabank.base.BaseTest;
import com.parabank.config.Config;
import com.parabank.reporting.ReportManager;
import com.parabank.reporting.Screenshots;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Writes the real outcome of every test into the Extent report.
 *
 * <p>This listener is registered in {@code testng.xml} and in the Surefire
 * configuration. Without that registration Extent produces an empty report while
 * the build looks green, which is what happened in the previous version of this
 * project.
 */
public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {
        ReportManager.extent();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String description = result.getMethod().getDescription();
        ReportManager.startTest(result.getMethod().getMethodName(), description, result.getMethod().getGroups());
        ReportManager.info("Class: " + result.getTestClass().getName());
        ReportManager.info("Browser: " + Config.get("browser") + " (headless=" + Config.get("headless") + ")");
        ReportManager.info("Application under test: " + Config.get("base.url"));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (Config.getBoolean("screenshot.on.success")) {
            attachScreenshot(result, "passed");
        }
        test(result).pass(MarkupHelper.createLabel(result.getName() + " PASSED", ExtentColor.GREEN));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        test(result).fail(result.getThrowable());
        attachScreenshot(result, "failed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        test(result).skip(MarkupHelper.createLabel(result.getName() + " SKIPPED", ExtentColor.AMBER));
        if (result.getThrowable() != null) {
            test(result).skip(result.getThrowable());
        }
        attachScreenshot(result, "skipped");
    }

    @Override
    public void onFinish(ITestContext context) {
        ReportManager.flush();
    }

    /** The report node for this result, created on demand so a listener callback can never lose a line. */
    private ExtentTest test(ITestResult result) {
        ExtentTest test = ReportManager.currentTest();
        if (test == null) {
            ReportManager.startTest(result.getMethod().getMethodName(),
                    result.getMethod().getDescription(), result.getMethod().getGroups());
            test = ReportManager.currentTest();
        }
        return test;
    }

    private void attachScreenshot(ITestResult result, String state) {
        WebDriver driver = BaseTest.currentDriver();
        if (driver == null) {
            return;
        }
        byte[] png = Screenshots.capture(driver);
        if (png.length == 0) {
            test(result).info("No screenshot available (" + state + ")");
            return;
        }
        String fileName = result.getName() + "-" + state + "-" + System.currentTimeMillis();
        Screenshots.save(png, fileName);
        // The path is relative to the report file, so the report shows the image
        // inline and still works when target/reports is uploaded as a whole.
        test(result).info("Screenshot (" + state + ")",
                MediaEntityBuilder.createScreenCaptureFromPath("screenshots/" + fileName + ".png", state).build());
    }
}
