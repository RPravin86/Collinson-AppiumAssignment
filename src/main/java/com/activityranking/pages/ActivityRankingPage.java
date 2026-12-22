package com.activityranking.pages;

import com.activityranking.enums.Direction;
import com.activityranking.models.ActivityResult;
import com.activityranking.models.DailyForecast;
import com.activityranking.utilities.DateTimeUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ActivityRankingPage extends BasePage {

    // Scroll limit: Bound gestures when assumed boundary markers are unreachable.
    private static final int MAX_SWIPES = 40;

    // Assumed locators: Use stable card keys and virtualized list boundaries.
    private final By results = locator("forecast_results", "forecastResults");
    private final By loading = locator("forecast_loading", "forecastLoading");
    private final By resultCity = locator("forecast_result_city", "forecastResultCity");
    private final By firstDay = locator("forecast_start", "forecastStart");
    private final By lastDay = locator("forecast_end", "forecastEnd");
    private final By dayCard = locator("forecast_day", "forecastDay");
    private final By cardKey = locator("forecast_day_key", "forecastDayKey");
    private final By cardCity = locator("forecast_city", "forecastCity");
    private final By date = locator("forecast_date", "forecastDate");
    private final By activityRow = locator("activity_row", "activityRow");
    private final By activityName = locator("activity_name", "activityName");
    private final By rank = locator("activity_rank", "activityRank");
    private final By reasoning = locator("activity_reasoning", "activityReasoning");

    // Raw activity data: Preserve rank text until numeric validation.
    public record ActivityRow(String name, String rank, String reasoning) {
        public ActivityResult toResult() {
            return new ActivityResult(name, Integer.parseInt(rank), reasoning);
        }
    }

    public record ForecastDay(String key, String city, String date, List<ActivityRow> activities) {
        public ForecastDay {
            activities = List.copyOf(activities);
        }

        public DailyForecast toForecast() {
            return new DailyForecast(DateTimeUtils.parseDate(date),
                    activities.stream().map(ActivityRow::toResult).toList());
        }
    }

    // Result synchronization: Wait for completed results matching the selected city.
    public void awaitResults(String city) {
        wait.until(ignored -> !wait.isVisible(loading)
                && wait.isVisible(results) && wait.isVisible(resultCity)
                && CitySearchPage.normalize(actions.text(resultCity))
                        .equals(CitySearchPage.normalize(city))
                && !wait.visibleElements(dayCard).isEmpty());
    }

    public List<ForecastDay> visibleDays() {
        return wait.visibleElements(dayCard).stream().map(this::readDay).toList();
    }

    // First forecast: Return to the first boundary before collecting data.
    public void scrollToFirstDay() {
        for (int i = 0; i <= MAX_SWIPES; i++) {
            if (wait.isVisible(firstDay)) {
                return;
            }
            if (i < MAX_SWIPES) {
                swipeAndWait(Direction.DOWN, firstDay);
            }
        }
        throw new IllegalStateException("First forecast day was not reached");
    }

    public List<ForecastDay> collectForecastDays() {
        scrollToFirstDay();
        // Ordered collection: Preserve display order while deduplicating overlapping viewports.
        Map<String, ForecastDay> collected = new LinkedHashMap<>();
        for (int i = 0; i <= MAX_SWIPES; i++) {
            for (ForecastDay day : visibleDays()) {
                ForecastDay previous = collected.putIfAbsent(day.key(), day);
                // Consistency check: Reject changed data for an already observed card.
                if (previous != null && !previous.equals(day)) {
                    throw new IllegalStateException("Forecast changed while scrolling: " + day.key());
                }
            }
            // Collection boundary: Continue to the end marker to detect extra sections.
            if (wait.isVisible(lastDay)) {
                return List.copyOf(collected.values());
            }
            if (i < MAX_SWIPES) {
                swipeAndWait(Direction.UP, lastDay);
            }
        }
        throw new IllegalStateException("Last forecast day was not reached");
    }

    // Scroll synchronization: Wait for viewport movement or the expected boundary.
    private void swipeAndWait(Direction direction, By boundary) {
        List<String> before = viewportSignature();
        gestures.swipe(wait.visible(results), direction);
        wait.until(ignored -> wait.isVisible(boundary)
                || !viewportSignature().equals(before));
    }

    // Viewport signature: Include card positions to detect movement within a day.
    private List<String> viewportSignature() {
        return wait.visibleElements(dayCard).stream()
                .map(card -> childText(card, cardKey) + ":" + card.getRect().getY())
                .toList();
    }

    // Forecast extraction: Read raw fields for independent business assertions.
    private ForecastDay readDay(WebElement card) {
        String key = childText(card, cardKey);
        // Card identity: Require a stable key for reliable forecast deduplication.
        if (key.isEmpty()) {
            throw new IllegalStateException("Forecast card has no stable identifier");
        }
        List<ActivityRow> activities = card.findElements(activityRow).stream()
                .map(row -> new ActivityRow(childText(row, activityName),
                        childText(row, rank), childText(row, reasoning))).toList();
        return new ForecastDay(key, childText(card, cardCity), childText(card, date), activities);
    }
}
