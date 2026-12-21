package com.parabank.reporting;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Captures the browser as a PNG and keeps a copy on disk next to the report, so
 * the images survive after the browser session is gone.
 */
public final class Screenshots {

    private static final Path DIRECTORY = Path.of("target", "reports", "screenshots");

    private Screenshots() {
    }

    public static byte[] capture(WebDriver driver) {
        if (!(driver instanceof TakesScreenshot screenshotCapable)) {
            return new byte[0];
        }
        try {
            return screenshotCapable.getScreenshotAs(OutputType.BYTES);
        } catch (RuntimeException e) {
            return new byte[0];
        }
    }

    public static Path save(byte[] png, String fileName) {
        try {
            Files.createDirectories(DIRECTORY);
            Path target = DIRECTORY.resolve(fileName + ".png");
            Files.write(target, png);
            return target;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the screenshot", e);
        }
    }
}
