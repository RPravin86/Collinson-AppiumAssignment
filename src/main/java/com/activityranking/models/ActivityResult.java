package com.activityranking.models;

// Activity data: Store parsed results for business assertions.
public record ActivityResult(String activityName, int rank, String reasoning) {
}
