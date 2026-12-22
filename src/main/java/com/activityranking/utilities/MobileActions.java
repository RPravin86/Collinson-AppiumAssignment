package com.activityranking.utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public final class MobileActions {

    private final WaitUtils wait;

    public MobileActions(WaitUtils wait) {
        this.wait = wait;
    }

    public void tap(By locator) {
        wait.clickable(locator).click();
    }

    public void clear(By locator) {
        wait.clickable(locator).clear();
    }

    // Text replacement: Clear existing text before entering the next query.
    public void replaceText(By locator, String text) {
        WebElement field = wait.clickable(locator);
        field.click();
        field.clear();
        if (!text.isEmpty()) {
            field.sendKeys(text);
        }
    }

    public String text(By locator) {
        return wait.visible(locator).getText();
    }
}
