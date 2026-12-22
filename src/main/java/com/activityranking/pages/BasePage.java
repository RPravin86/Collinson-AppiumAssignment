package com.activityranking.pages;

import com.activityranking.config.ConfigManager;
import com.activityranking.driver.DriverManager;
import com.activityranking.enums.Platform;
import com.activityranking.utilities.GestureUtils;
import com.activityranking.utilities.KeyboardUtils;
import com.activityranking.utilities.MobileActions;
import com.activityranking.utilities.WaitUtils;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public abstract class BasePage {

    // Session binding: Bind page objects to the current scenario driver.
    protected final AppiumDriver driver = DriverManager.getDriver();
    protected final Platform platform = DriverManager.getDevice().platform();
    protected final WaitUtils wait = new WaitUtils(driver,
            new ConfigManager(platform).getInt("explicit.wait.seconds"));
    protected final MobileActions actions = new MobileActions(wait);
    protected final GestureUtils gestures = new GestureUtils(driver);
    protected final KeyboardUtils keyboard = new KeyboardUtils(driver, wait);

    // Locator strategy: Use Android resource IDs and iOS accessibility IDs.
    protected By locator(String androidId, String iosId) {
        return platform == Platform.ANDROID ? By.id(androidId) : AppiumBy.accessibilityId(iosId);
    }

    // Child lookup: Read fields within their parent to avoid unrelated matches.
    protected String childText(WebElement parent, By locator) {
        return parent.findElements(locator).stream()
                .findFirst().map(WebElement::getText).orElse("").strip();
    }
}
