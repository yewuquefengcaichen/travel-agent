package com.resumeagent.travelagent.travel;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TravelPlanRequest(
        @NotBlank(message = "出发城市不能为空")
        @Size(max = 120, message = "出发城市不能超过 120 个字符")
        String departureCity,

        @NotBlank(message = "目的地不能为空")
        @Size(max = 120, message = "目的地不能超过 120 个字符")
        String destination,

        @Min(value = 1, message = "旅行天数不能小于 1 天")
        @Max(value = 30, message = "旅行天数不能超过 30 天")
        int days,

        @NotBlank(message = "预算不能为空")
        @Size(max = 120, message = "预算不能超过 120 个字符")
        String budget,

        @NotBlank(message = "同行人不能为空")
        @Size(max = 120, message = "同行人不能超过 120 个字符")
        String companions,

        @NotBlank(message = "兴趣偏好不能为空")
        @Size(max = 1000, message = "兴趣偏好不能超过 1000 个字符")
        String interests,

        @NotBlank(message = "旅行风格不能为空")
        @Size(max = 120, message = "旅行风格不能超过 120 个字符")
        String travelStyle
) {
}
