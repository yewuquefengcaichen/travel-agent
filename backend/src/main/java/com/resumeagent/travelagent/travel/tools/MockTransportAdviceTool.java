package com.resumeagent.travelagent.travel.tools;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "travel.tools", name = "provider", havingValue = "mock", matchIfMissing = true)
public class MockTransportAdviceTool implements TravelTool<TransportAdviceToolInput, TransportAdviceToolOutput> {

    @Override
    public String getName() {
        return "MockTransportAdviceTool";
    }

    @Override
    public String getDescription() {
        return "生成城际和市内交通建议";
    }

    @Override
    public TransportAdviceToolOutput execute(TransportAdviceToolInput input) {
        String arrival = input.departureCity().equals(input.destination())
                ? "同城游玩，建议直接以地铁、公交和打车组合"
                : input.departureCity() + "到" + input.destination() + "优先查询高铁/动车；距离较远时比较早班机";
        if (input.destination().contains("川西")) {
            arrival = "川西路线建议自驾或包车，不建议临时拼接公共交通";
        }
        return new TransportAdviceToolOutput(
                arrival,
                List.of("市内优先地铁/网约车组合", "晚间返回住宿点避免过长步行", "同一天景点尽量按片区串联"),
                List.of("首日安排轻量行程，给抵达交通留缓冲", "每日最多安排 2-3 个核心点", "跨区移动放在午后或晚高峰前"),
                List.of("真实耗时需接入地图路线 API 后进一步校验")
        );
    }
}
