package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.RecommendationsResponseDto;
import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.entity.User;
import com.cbh.tomatobook.service.InsightService;
import com.cbh.tomatobook.service.UserService;
import com.cbh.tomatobook.service.impl.InsightServiceImpl;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/insights")
public class InsightController {

    private final InsightService insightService;
    private final UserService userService;

    public InsightController(InsightService insightService, UserService userService) {
        this.insightService = insightService;
        this.userService = userService;
    }

    private User currentUser(Authentication authentication) {
        if (authentication == null) throw new RuntimeException("Unauthenticated");
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    @GetMapping("/recommendations")
    public Result<RecommendationsResponseDto> recommendations(
            Authentication authentication,
            @RequestParam(defaultValue = "7d") String range,
            @RequestParam(defaultValue = "0") int ai
    ) {
        Long userId = currentUser(authentication).getId();

        if (ai == 1) {
            return Result.success(((InsightServiceImpl) insightService).recommendTop3Ai(userId, range));

        }

        return Result.success(insightService.recommendTop3(userId, range));
    }


}
