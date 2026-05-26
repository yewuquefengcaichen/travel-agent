package com.resumeagent.travelagent.travel.agent;

import static org.assertj.core.api.Assertions.assertThat;

import com.resumeagent.travelagent.travel.TravelPlanRequest;
import com.resumeagent.travelagent.travel.model.TravelPlanStructuredResult;
import com.resumeagent.travelagent.travel.tools.BudgetEstimateToolInput;
import com.resumeagent.travelagent.travel.tools.BudgetEstimateToolOutput;
import com.resumeagent.travelagent.travel.tools.MockBudgetEstimateTool;
import com.resumeagent.travelagent.travel.tools.MockPoiSearchTool;
import com.resumeagent.travelagent.travel.tools.MockTransportAdviceTool;
import com.resumeagent.travelagent.travel.tools.MockWeatherTool;
import com.resumeagent.travelagent.travel.tools.PoiSearchToolInput;
import com.resumeagent.travelagent.travel.tools.PoiSearchToolOutput;
import com.resumeagent.travelagent.travel.tools.TransportAdviceToolInput;
import com.resumeagent.travelagent.travel.tools.TransportAdviceToolOutput;
import com.resumeagent.travelagent.travel.tools.WeatherToolInput;
import com.resumeagent.travelagent.travel.tools.WeatherToolOutput;
import org.junit.jupiter.api.Test;

class TravelPlanStructuredResultFactoryTest {

    private final TravelPlanStructuredResultFactory factory = new TravelPlanStructuredResultFactory();
    private final TravelPlanStructuredResultValidator validator = new TravelPlanStructuredResultValidator();

    @Test
    void mockStructuredResultShouldSatisfyCoreEvalRules() {
        TravelPlanRequest request = new TravelPlanRequest(
                "成都",
                "重庆",
                3,
                "3000 元以内",
                "朋友",
                "美食、城市漫步、拍照",
                "轻松不赶路"
        );

        WeatherToolOutput weather = new MockWeatherTool().execute(new WeatherToolInput(request.destination(), request.days(), null));
        PoiSearchToolOutput poi = new MockPoiSearchTool().execute(new PoiSearchToolInput(request.destination(), request.interests(), request.days(), request.companions()));
        TransportAdviceToolOutput transport = new MockTransportAdviceTool().execute(new TransportAdviceToolInput(request.departureCity(), request.destination(), request.days()));
        BudgetEstimateToolOutput budget = new MockBudgetEstimateTool().execute(new BudgetEstimateToolInput(request.destination(), request.days(), request.budget(), request.companions(), request.travelStyle()));

        TravelPlanStructuredResult result = factory.create(request, weather, poi, transport, budget);

        validator.validate(result);
        assertThat(result.dailyPlans()).hasSize(request.days());
        assertThat(result.weatherSummary()).contains(request.destination());
        assertThat(result.transportSummary()).isNotBlank();
        assertThat(result.riskWarnings()).isNotEmpty();
        assertThat(result.dailyPlans())
                .allSatisfy(day -> {
                    assertThat(day.morningActivities()).isNotEmpty();
                    assertThat(day.afternoonActivities()).isNotEmpty();
                    assertThat(day.eveningActivities()).isNotEmpty();
                    assertThat(day.meals()).isNotEmpty();
                });
    }
}
