package com.activityranking.utilities;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.HasOnScreenKeyboard;
import io.appium.java_client.HidesKeyboard;

public final class KeyboardUtils {

    private final AppiumDriver driver;
    private final WaitUtils wait;

    public KeyboardUtils(AppiumDriver driver, WaitUtils wait) {
        this.driver = driver;
        this.wait = wait;
    }

    // Keyboard detection: Use Appium interfaces shared by both drivers.
    public boolean isShown() {
        return ((HasOnScreenKeyboard) driver).isKeyboardShown();
    }

    // Keyboard dismissal: Hide only when shown, then wait for disappearance.
    public void dismiss() {
        if (isShown()) {
            ((HidesKeyboard) driver).hideKeyboard();
        }
        waitForVisibility(false);
    }

    public void waitForVisibility(boolean visible) {
        wait.until(ignored -> isShown() == visible);
    }
}
