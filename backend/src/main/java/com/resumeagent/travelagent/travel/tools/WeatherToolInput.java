package com.resumeagent.travelagent.travel.tools;

public record WeatherToolInput(
        String destination,
        int days,
        String travelDates
) {
}
