package com.activityranking.utilities;

import com.activityranking.driver.DriverManager;
import org.openqa.selenium.OutputType;

public final class ScreenshotUtils {

    private ScreenshotUtils() {
    }

    // Failure evidence: Return screenshot bytes for scenario attachments.
    public static byte[] capture() {
        return DriverManager.getDriver().getScreenshotAs(OutputType.BYTES);
    }
}
