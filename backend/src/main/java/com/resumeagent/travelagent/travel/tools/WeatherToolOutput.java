package com.resumeagent.travelagent.travel.tools;

import java.util.List;

public record WeatherToolOutput(
        String summary,
        List<DailyWeather> dailyWeather,
        List<String> warnings,
        List<String> packingAdvice
) {
}
