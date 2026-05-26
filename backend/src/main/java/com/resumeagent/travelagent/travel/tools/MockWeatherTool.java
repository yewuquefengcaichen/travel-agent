package com.resumeagent.travelagent.travel.tools;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "travel.tools", name = "provider", havingValue = "mock", matchIfMissing = true)
public class MockWeatherTool implements TravelTool<WeatherToolInput, WeatherToolOutput> {

    @Override
    public String getName() {
        return "MockWeatherTool";
    }

    @Override
    public String getDescription() {
        return "根据目的地生成可替换为真实 API 的天气建议";
    }

    @Override
    public WeatherToolOutput execute(WeatherToolInput input) {
        List<DailyWeather> daily = new ArrayList<>();
        boolean rainy = input.destination().contains("贵阳")
                || input.destination().contains("乐山")
                || input.destination().contains("重庆");
        for (int day = 1; day <= input.days(); day++) {
            String condition = rainy && day % 2 == 0 ? "小雨" : (day % 3 == 0 ? "多云" : "晴");
            String range = input.destination().contains("川西") ? "8-19℃" : "18-27℃";
            String advice = "小雨".equals(condition) ? "优先室内景点和短距离交通" : "适合户外步行和拍照";
            daily.add(new DailyWeather(day, condition, range, advice));
        }
        List<String> warnings = rainy ? List.of("可能出现阵雨，建议准备雨具") : List.of("注意防晒和补水");
        List<String> packing = rainy ? List.of("折叠伞", "防滑鞋", "轻薄外套") : List.of("防晒霜", "遮阳帽", "舒适步行鞋");
        return new WeatherToolOutput(input.destination() + "未来 " + input.days() + " 天游玩天气以" + daily.get(0).condition() + "为主", daily, warnings, packing);
    }
}
