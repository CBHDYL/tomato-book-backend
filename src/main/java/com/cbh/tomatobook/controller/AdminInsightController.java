package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.RecommendationsResponseDto;
import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.service.InsightService;
import com.cbh.tomatobook.service.impl.InsightServiceImpl;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/insights")
public class AdminInsightController {

    private final InsightService insightService;

    public AdminInsightController(InsightService insightService) {
        this.insightService = insightService;
    }

    
    @GetMapping("/{userId}/recommendations")
    public Result<RecommendationsResponseDto> recommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "7d") String range,
            @RequestParam(defaultValue = "0") int ai
    ) {
        if (ai == 1) {

            if (insightService instanceof InsightServiceImpl impl) {
                return Result.success(impl.recommendTop3Ai(userId, range));
            }

            return Result.error("InsightService is not InsightServiceImpl, cannot use ai=1");
        }

        return Result.success(insightService.recommendTop3(userId, range));
    }

    
    @PostMapping("/{userId}/recompute")
    public Result<RecommendationsResponseDto> recompute(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "7d") String range,
            @RequestParam(defaultValue = "0") int ai
    ) {

        return recommendations(userId, range, ai);
    }
}
