package com.activityranking.models;

import java.time.LocalDate;
import java.util.List;

public record DailyForecast(LocalDate date, List<ActivityResult> activities) {

    // Immutable list: Copy activities to prevent later modification.
    public DailyForecast {
        activities = List.copyOf(activities);
    }
}
