package com.activityranking.steps;

import com.activityranking.enums.ActivityType;
import com.activityranking.pages.ActivityRankingPage;
import com.activityranking.pages.ActivityRankingPage.ActivityRow;
import com.activityranking.pages.ActivityRankingPage.ForecastDay;
import com.activityranking.pages.CitySearchPage;
import com.activityranking.utilities.DateTimeUtils;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ActivityRankingSteps {

    private ActivityRankingPage page;
    private List<ForecastDay> forecasts;
    private ForecastDay firstDay;
    private String selectedCity;
    private Instant resultsReadyAt;

    private ActivityRankingPage page() {
        if (page == null) {
            page = new ActivityRankingPage();
        }
        return page;
    }

    // Result refresh: Reset cached forecast data when the selected city changes.
    @Then("the activity ranking results for {string} are displayed")
    @Then("the activity ranking results for {string} should be displayed")
    public void resultsDisplayed(String city) {
        page().awaitResults(city);
        selectedCity = city;
        resultsReadyAt = Instant.now();
        forecasts = null;
        firstDay = null;
    }

    @Then("the first forecast day should be accessible")
    public void firstDayAccessible() {
        page().scrollToFirstDay();
        List<ForecastDay> visible = page().visibleDays();
        Assert.assertFalse(visible.isEmpty(), "First forecast day is missing");
        firstDay = visible.get(0);
    }

    @When("I scroll through the activity ranking results to the last forecast day")
    public void scrollToLastDay() {
        forecasts = page().collectForecastDays();
    }

    @Then("all {int} forecast days should have been accessible")
    public void daysAccessible(int count) {
        Assert.assertEquals(days().size(), count, "Unexpected forecast day count");
    }

    @Then("each forecast day should have a displayed date")
    public void displayedDates() {
        for (ForecastDay day : days()) {
            Assert.assertFalse(day.date().isBlank(), "Missing date for " + day.key());
            DateTimeUtils.parseDate(day.date());
        }
    }

    // Date uniqueness: Check section count and distinct date count.
    @Then("exactly {int} distinct forecast dates should be displayed")
    public void distinctDates(int count) {
        Assert.assertEquals(days().size(), count, "Unexpected forecast section count");
        Assert.assertEquals(new HashSet<>(dates()).size(), count, "Duplicate or missing date");
    }

    @Then("the forecast dates should be consecutive without gaps or duplicates")
    public void consecutiveDates() {
        Assert.assertTrue(DateTimeUtils.isConsecutive(dates()), "Non-consecutive forecast dates");
    }

    @Then("the forecast dates should be displayed in ascending chronological order")
    public void ascendingDates() {
        List<LocalDate> dates = dates();
        Assert.assertEquals(dates, dates.stream().sorted().toList(), "Dates are out of order");
    }

    // Date reference: Use result retrieval time to avoid midnight-related false failures.
    @Then("the forecast should start on the current date in {string}")
    public void startsToday(String zone) {
        LocalDate expected = resultsReadyAt.atZone(ZoneId.of(zone)).toLocalDate();
        Assert.assertEquals(dates().get(0), expected, "Incorrect first forecast date");
    }

    @Then("the last forecast day should display its activity information")
    public void lastDayActivities() {
        ForecastDay last = days().get(days().size() - 1);
        Assert.assertTrue(page().visibleDays().contains(last), "Last forecast day not visible");
        assertActivityInformation(last);
    }

    @When("I scroll back to the first forecast day")
    public void returnToFirstDay() {
        page().scrollToFirstDay();
    }

    // Scroll recovery: Compare the initial snapshot after returning to day one.
    @Then("the first forecast day and its activity information should still be available")
    public void firstDayRetained() {
        List<ForecastDay> visible = page().visibleDays();
        Assert.assertFalse(visible.isEmpty(), "First forecast day is missing");
        Assert.assertEquals(visible.get(0), firstDay, "First forecast day changed after scrolling");
        assertActivityInformation(visible.get(0));
    }

    // Activity expectation: Convert Gherkin table values into expected activity names.
    @Then("each of the {int} forecast days should include the following activities:")
    public void expectedActivities(int count, DataTable table) {
        daysAccessible(count);
        Set<String> expected = new HashSet<>(table.asMaps(String.class, String.class).stream()
                .map(row -> row.get("activity")).toList());
        for (ForecastDay day : days()) {
            Set<String> actual = day.activities().stream()
                    .map(ActivityRow::name).collect(Collectors.toSet());
            Assert.assertTrue(actual.containsAll(expected), "Missing activity on " + day.date());
        }
    }

    @Then("every activity across the {int} forecast days should have a supported activity name")
    public void supportedActivities(int count) {
        Set<String> supported = Arrays.stream(ActivityType.values())
                .map(ActivityType::getDisplayName).collect(Collectors.toSet());
        for (ActivityRow row : activities(count)) {
            Assert.assertTrue(supported.contains(row.name()), "Unsupported activity: " + row.name());
        }
    }

    @Then("each of the {int} forecast days should contain exactly {int} activities")
    public void activityCount(int days, int activities) {
        daysAccessible(days);
        for (ForecastDay day : days()) {
            Assert.assertEquals(day.activities().size(), activities, "Activity count on " + day.date());
        }
    }

    @Then("activity names should be unique within each forecast day")
    public void uniqueActivityNames() {
        for (ForecastDay day : days()) {
            long unique = day.activities().stream().map(ActivityRow::name).distinct().count();
            Assert.assertEquals(unique, (long) day.activities().size(), "Duplicate activity: " + day.date());
        }
    }

    @Then("every activity across the {int} forecast days should have a displayed rank")
    public void displayedRanks(int count) {
        for (ActivityRow row : activities(count)) {
            Assert.assertFalse(row.rank().isBlank(), "Missing rank: " + row.name());
        }
    }

    // Rank validation: Check displayed numeric format before parsing the rank.
    @Then("each activity rank should be an integer between {int} and {int} inclusive")
    public void rankRange(int min, int max) {
        for (ActivityRow row : activities(7)) {
            Assert.assertTrue(row.rank().matches("-?\\d+"), "Non-integer rank: " + row.rank());
            int value = row.toResult().rank();
            Assert.assertTrue(value >= min && value <= max, "Rank out of range: " + value);
        }
    }

    @Then("every activity across the {int} forecast days should have non-empty ranking reasoning")
    public void nonEmptyReasoning(int count) {
        for (ActivityRow row : activities(count)) {
            Assert.assertFalse(row.reasoning().isBlank(), "Missing reasoning: " + row.name());
        }
    }

    @Then("the reasoning should not contain null or undefined placeholders")
    public void validReasoning() {
        for (ActivityRow row : activities(7)) {
            Assert.assertFalse(row.reasoning().matches("(?is).*\\b(null|undefined)\\b.*"),
                    "Invalid reasoning: " + row.reasoning());
        }
    }

    // Stale forecasts: Verify every card belongs to the newly selected city.
    @Then("the previous city's ranking sections should not be retained or appended")
    public void noPreviousCityResults() {
        distinctDates(7);
        Assert.assertNotNull(selectedCity, "No selected city recorded");
        for (ForecastDay day : days()) {
            Assert.assertEquals(CitySearchPage.normalize(day.city()),
                    CitySearchPage.normalize(selectedCity), "Stale forecast section: " + day.key());
        }
    }

    // Forecast cache: Reuse one result snapshot across business assertions.
    private List<ForecastDay> days() {
        if (forecasts == null) {
            forecasts = page().collectForecastDays();
        }
        Assert.assertFalse(forecasts.isEmpty(), "No forecast days found");
        return forecasts;
    }

    private List<LocalDate> dates() {
        return days().stream().map(day -> DateTimeUtils.parseDate(day.date())).toList();
    }

    // Activity extraction: Ensure each day has data before flattening activity rows.
    private List<ActivityRow> activities(int count) {
        daysAccessible(count);
        for (ForecastDay day : days()) {
            Assert.assertFalse(day.activities().isEmpty(), "No activities on " + day.date());
        }
        return days().stream().flatMap(day -> day.activities().stream()).toList();
    }

    private void assertActivityInformation(ForecastDay day) {
        Assert.assertFalse(day.activities().isEmpty(), "No activities on " + day.date());
        for (ActivityRow row : day.activities()) {
            Assert.assertFalse(row.name().isBlank(), "Missing activity name");
            Assert.assertFalse(row.rank().isBlank(), "Missing activity rank");
            Assert.assertFalse(row.reasoning().isBlank(), "Missing activity reasoning");
        }
    }
}
