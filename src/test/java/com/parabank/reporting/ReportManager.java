package com.parabank.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.parabank.config.Config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Owns the single ExtentReports instance for the run.
 *
 * <p>The report is created once per JVM and flushed once, in the listener's
 * {@code onFinish}. Each test gets its own {@link ExtentTest} held in a
 * ThreadLocal, so one test's log lines and failures cannot leak into another.
 */
public final class ReportManager {

    private static final Path REPORT_FILE = Path.of("target", "reports", "ParaBank-Test-Report.html");
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private static ExtentReports extent;

    private ReportManager() {
    }

    public static synchronized ExtentReports extent() {
        if (extent == null) {
            try {
                Files.createDirectories(REPORT_FILE.getParent());
            } catch (IOException e) {
                throw new UncheckedIOException("Could not create the report directory", e);
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_FILE.toString());
            spark.config().setTheme(Theme.DARK);
            spark.config().setDocumentTitle("ParaBank Automation Report");
            spark.config().setReportName("ParaBank UI Regression");
            spark.config().setTimelineEnabled(true);

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Application", Config.get("base.url"));
            extent.setSystemInfo("Browser", Config.get("browser"));
            extent.setSystemInfo("Headless", Config.get("headless"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name") + " " + System.getProperty("os.arch"));
        }
        return extent;
    }

    public static void startTest(String name, String description, String[] groups) {
        ExtentTest test = extent().createTest(name, description == null ? "" : description);
        if (groups != null) {
            for (String group : groups) {
                test.assignCategory(group);
            }
        }
        CURRENT_TEST.set(test);
    }

    /** The report node for the running test, or null when no test is running yet. */
    public static ExtentTest currentTest() {
        return CURRENT_TEST.get();
    }

    /** Logs a line on the running test. Lines logged before a test starts are dropped. */
    public static void info(String message) {
        ExtentTest test = CURRENT_TEST.get();
        if (test != null) {
            test.info(message);
        }
    }

    public static void endTest() {
        CURRENT_TEST.remove();
    }

    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }

    public static Path reportFile() {
        return REPORT_FILE;
    }
}
