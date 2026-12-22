package com.activityranking.utilities;

import com.activityranking.enums.Direction;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.List;

public final class GestureUtils {

    private final AppiumDriver driver;

    public GestureUtils(AppiumDriver driver) {
        this.driver = driver;
    }

    public void swipe(WebElement area, Direction direction) {
        // Viewport clipping: Restrict swipe coordinates to the visible element area.
        Rectangle rect = area.getRect();
        Dimension viewport = driver.manage().window().getSize();
        int left = Math.max(0, rect.getX());
        int top = Math.max(0, rect.getY());
        int right = Math.min(viewport.getWidth() - 1, rect.getX() + rect.getWidth() - 1);
        int bottom = Math.min(viewport.getHeight() - 1, rect.getY() + rect.getHeight() - 1);

        if (right - left < 10 || bottom - top < 10) {
            throw new IllegalStateException("Swipe area is outside the viewport");
        }

        // Gesture margins: Avoid edges and system controls.
        int x1 = left + (right - left) / 4;
        int x2 = right - (right - left) / 4;
        int y1 = top + (bottom - top) / 4;
        int y2 = bottom - (bottom - top) / 4;
        int centerX = (left + right) / 2;
        int centerY = (top + bottom) / 2;

        // Swipe direction: Describe finger movement rather than content movement.
        switch (direction) {
            case UP -> swipe(centerX, y2, centerX, y1);
            case DOWN -> swipe(centerX, y1, centerX, y2);
            case LEFT -> swipe(x2, centerY, x1, centerY);
            case RIGHT -> swipe(x1, centerY, x2, centerY);
        }
    }

    // Touch action: Perform a W3C gesture on either platform.
    private void swipe(int startX, int startY, int endX, int endY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence sequence = new Sequence(finger, 0);
        sequence.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), startX, startY));
        sequence.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        sequence.addAction(finger.createPointerMove(Duration.ofMillis(500),
                PointerInput.Origin.viewport(), endX, endY));
        sequence.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(sequence));
    }
}
