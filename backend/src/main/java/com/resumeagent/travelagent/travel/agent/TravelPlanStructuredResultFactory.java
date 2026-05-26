package com.resumeagent.travelagent.travel.agent;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.resumeagent.travelagent.travel.TravelPlanRequest;
import com.resumeagent.travelagent.travel.model.Activity;
import com.resumeagent.travelagent.travel.model.BudgetBreakdown;
import com.resumeagent.travelagent.travel.model.DailyPlan;
import com.resumeagent.travelagent.travel.model.MealSuggestion;
import com.resumeagent.travelagent.travel.model.TravelPlanStructuredResult;
import com.resumeagent.travelagent.travel.tools.BudgetEstimateToolOutput;
import com.resumeagent.travelagent.travel.tools.DailyWeather;
import com.resumeagent.travelagent.travel.tools.PoiCandidate;
import com.resumeagent.travelagent.travel.tools.PoiSearchToolOutput;
import com.resumeagent.travelagent.travel.tools.TransportAdviceToolOutput;
import com.resumeagent.travelagent.travel.tools.WeatherToolOutput;
import org.springframework.stereotype.Component;

@Component
public class TravelPlanStructuredResultFactory {

    public TravelPlanStructuredResult create(
            TravelPlanRequest request,
            WeatherToolOutput weather,
            PoiSearchToolOutput poi,
            TransportAdviceToolOutput transport,
            BudgetEstimateToolOutput budget
    ) {
        List<DailyPlan> dailyPlans = new ArrayList<>();
        List<PoiCandidate> candidates = poi == null ? List.of() : poi.poiCandidates();

        for (int day = 1; day <= request.days(); day++) {
            DailyWeather dayWeather = weather == null || weather.dailyWeather().isEmpty()
                    ? new DailyWeather(day, "多云", "18-26℃", "按常规城市行程安排")
                    : weather.dailyWeather().get(Math.min(day - 1, weather.dailyWeather().size() - 1));
            PoiCandidate morningPoi = candidateAt(candidates, day - 1, request.destination());
            PoiCandidate afternoonPoi = candidateAt(candidates, day, request.destination());
            PoiCandidate eveningPoi = candidateAt(candidates, day + 1, request.destination());
            BigDecimal dayCost = BigDecimal.valueOf(Math.max(220, (budget == null ? 480 : budget.totalEstimated() / Math.max(1, request.days()))));

            dailyPlans.add(new DailyPlan(
                    day,
                    "Day " + day,
                    request.destination() + "第 " + day + " 天",
                    day == 1 ? "抵达与轻量适应" : "分区深度体验",
                    List.of(activity("09:30-11:30", morningPoi, "上午优先安排核心体验，降低下午不确定性", dayWeather)),
                    List.of(activity("14:00-17:00", afternoonPoi, "下午按片区继续游玩，避免跨城跳点", dayWeather)),
                    List.of(activity("19:00-21:00", eveningPoi, "晚上以餐饮和夜景收尾，控制返程距离", dayWeather)),
                    List.of(
                            new MealSuggestion("12:00-13:00", request.destination() + "本地午餐", "本地菜", "核心街区", BigDecimal.valueOf(70), "靠近下午行程，减少折返"),
                            new MealSuggestion("18:00-19:00", request.destination() + "特色晚餐", "特色餐饮", "住宿周边", BigDecimal.valueOf(100), "方便晚间回程")
                    ),
                    transport == null ? List.of("同一天景点按片区安排") : transport.routeTips(),
                    dayCost,
                    List.of(dayWeather.advice())
            ));
        }

        BudgetBreakdown breakdown = budget == null
                ? new BudgetBreakdown("CNY", BigDecimal.valueOf(0), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, "预算工具不可用")
                : budget.breakdown();

        return new TravelPlanStructuredResult(
                request.destination() + " " + request.days() + " 日 AI 旅行计划",
                request.departureCity() + "出发，" + request.companions() + "同行，偏好" + request.interests(),
                request.departureCity(),
                request.destination(),
                request.days(),
                request.budget(),
                request.companions(),
                request.interests(),
                request.travelStyle(),
                buildHighlights(request, poi),
                dailyPlans,
                breakdown,
                weather == null ? "天气工具不可用，按常规季节假设安排" : weather.summary(),
                transport == null ? "交通工具不可用，按公共交通优先假设安排" : transport.arrivalAdvice(),
                poi == null || poi.poiCandidates().isEmpty() ? "POI 工具未返回候选，使用通用城市体验" : "已筛选 " + poi.poiCandidates().size() + " 个候选点",
                buildWarnings(weather, poi, transport, budget),
                weather == null ? List.of("舒适步行鞋", "充电宝") : weather.packingAdvice(),
                List.of("热门餐厅提前排队或预约", "每天保留 30-60 分钟交通缓冲", "优先选择住宿附近收尾"),
                List.of("Mock 工具结果用于 MVP 演示，可替换为真实天气、地图和 POI API", "实际开放时间和票价出发前需要二次确认"),
                LocalDateTime.now()
        );
    }

    private Activity activity(String timeRange, PoiCandidate candidate, String reason, DailyWeather weather) {
        boolean sensitive = "小雨".equals(weather.condition()) && !candidate.tags().contains("雨天备选");
        return new Activity(
                timeRange,
                candidate.name(),
                candidate.reason(),
                candidate.address(),
                reason,
                BigDecimal.valueOf(candidate.category().contains("美食") ? 100 : 60),
                candidate.tags(),
                candidate.score() >= 4.6 ? 1 : 2,
                sensitive ? "改为室内商圈、博物馆或咖啡街区" : "",
                sensitive
        );
    }

    private PoiCandidate candidateAt(List<PoiCandidate> candidates, int index, String destination) {
        if (candidates.isEmpty()) {
            return new PoiCandidate(destination + "核心街区", "城市体验", destination + "市中心", 4.2, "通用核心体验，便于交通衔接", List.of("城市漫步"));
        }
        return candidates.get(Math.floorMod(index, candidates.size()));
    }

    private List<String> buildHighlights(TravelPlanRequest request, PoiSearchToolOutput poi) {
        List<String> highlights = new ArrayList<>();
        highlights.add("按" + request.travelStyle() + "节奏组织每天行程");
        highlights.add("围绕" + request.interests() + "筛选体验");
        if (poi != null && !poi.poiCandidates().isEmpty()) {
            highlights.add("优先使用工具返回的 POI 候选点");
        }
        return highlights;
    }

    private List<String> buildWarnings(
            WeatherToolOutput weather,
            PoiSearchToolOutput poi,
            TransportAdviceToolOutput transport,
            BudgetEstimateToolOutput budget
    ) {
        List<String> warnings = new ArrayList<>();
        if (weather != null) {
            warnings.addAll(weather.warnings());
        }
        if (poi != null) {
            warnings.addAll(poi.warnings());
        }
        if (transport != null) {
            warnings.addAll(transport.warnings());
        }
        if (budget != null) {
            warnings.addAll(budget.warnings());
        }
        return warnings.stream().distinct().toList();
    }
}
