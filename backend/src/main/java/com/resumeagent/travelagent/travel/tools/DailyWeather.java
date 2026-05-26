package com.resumeagent.travelagent.travel.tools;

public record DailyWeather(
        int dayNumber,
        String condition,
        String temperatureRange,
        String advice
) {
}
