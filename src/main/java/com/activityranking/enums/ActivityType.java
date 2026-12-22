package com.activityranking.enums;

// Supported activities: Define expected display names for business assertions.
public enum ActivityType {
    SKIING("Skiing"),
    SURFING("Surfing"),
    OUTDOOR_SIGHTSEEING("Outdoor Sightseeing"),
    INDOOR_SIGHTSEEING("Indoor Sightseeing");

    private final String displayName;

    ActivityType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
