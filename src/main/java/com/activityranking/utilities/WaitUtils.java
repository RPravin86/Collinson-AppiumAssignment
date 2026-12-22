package com.activityranking.utilities;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

public final class WaitUtils {

    private final AppiumDriver driver;
    private final WebDriverWait wait;

    // Explicit wait: Poll conditions and retry stale references.
    public WaitUtils(AppiumDriver driver, int timeoutSeconds) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.pollingEvery(Duration.ofMillis(300));
        wait.ignoring(StaleElementReferenceException.class);
    }

    // Custom wait: Support asynchronous conditions without fixed sleeps.
    public <T> T until(Function<WebDriver, T> condition) {
        return wait.until(condition);
    }

    public WebElement visible(By locator) {
        return until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement clickable(By locator) {
        return until(ExpectedConditions.elementToBeClickable(locator));
    }

    public void invisible(By locator) {
        until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    // Visible elements: Return displayed matches or an empty list.
    public List<WebElement> visibleElements(By locator) {
        return driver.findElements(locator).stream().filter(WebElement::isDisplayed).toList();
    }

    public boolean isVisible(By locator) {
        return !visibleElements(locator).isEmpty();
    }
}
