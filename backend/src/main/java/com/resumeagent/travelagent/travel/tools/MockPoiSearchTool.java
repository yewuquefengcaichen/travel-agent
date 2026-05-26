package com.resumeagent.travelagent.travel.tools;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "travel.tools", name = "provider", havingValue = "mock", matchIfMissing = true)
public class MockPoiSearchTool implements TravelTool<PoiSearchToolInput, PoiSearchToolOutput> {

    @Override
    public String getName() {
        return "MockPoiSearchTool";
    }

    @Override
    public String getDescription() {
        return "根据目的地和兴趣返回景点候选";
    }

    @Override
    public PoiSearchToolOutput execute(PoiSearchToolInput input) {
        String city = input.destination();
        List<PoiCandidate> candidates = new ArrayList<>();
        if (input.interests().contains("美食")) {
            candidates.add(new PoiCandidate(city + "本地小吃街", "美食", city + "核心商圈", 4.6, "匹配美食兴趣，适合晚间安排", List.of("美食", "夜游")));
        }
        if (input.interests().contains("博物馆") || input.companions().contains("亲子")) {
            candidates.add(new PoiCandidate(city + "城市博物馆", "文化", city + "市中心", 4.7, "室内稳定，适合了解城市背景", List.of("文化", "雨天备选")));
        }
        if (input.interests().contains("拍照")) {
            candidates.add(new PoiCandidate(city + "老街观景点", "街区", city + "老城区", 4.5, "街景层次丰富，适合轻松拍照", List.of("拍照", "城市漫步")));
        }
        if (input.interests().contains("自然景观")) {
            candidates.add(new PoiCandidate(city + "近郊公园", "自然", city + "近郊", 4.4, "适合低强度自然路线", List.of("自然", "低强度")));
        }
        if (candidates.isEmpty()) {
            candidates.add(new PoiCandidate(city + "核心街区", "城市体验", city + "中心区", 4.3, "通用城市首站，交通和餐饮方便", List.of("城市漫步")));
        }
        return new PoiSearchToolOutput(candidates, candidates.stream().map(PoiCandidate::category).distinct().toList(), List.of("mock POI 结果用于开发验证，真实评分需接入地图或点评 API"));
    }
}
