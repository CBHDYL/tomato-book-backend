package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.PomodoroSessionDto;
import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.entity.User;
import com.cbh.tomatobook.service.PomodoroSessionService;
import com.cbh.tomatobook.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/pomodoro/sessions")
public class PomodoroSessionController {

    private final PomodoroSessionService service;
    private final UserService userService;

    @Autowired
    public PomodoroSessionController(PomodoroSessionService service, UserService userService) {
        this.service = service;
        this.userService = userService;
    }


    private User currentUser(Authentication authentication) {
        if (authentication == null) throw new RuntimeException("Unauthenticated");
        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    @PostMapping
    public Result<?> create(Authentication authentication,
                            @RequestBody PomodoroSessionDto dto) {

        Long userId = currentUser(authentication).getId();
        service.create(userId, dto);
        return Result.success();
    }

    @GetMapping
    public Result<List<PomodoroSessionDto>> list(
            Authentication authentication,
            @RequestParam(value = "range", required = false) String range
    ) {
        Long userId = currentUser(authentication).getId();

        if (range == null || range.isBlank()) {
            return Result.success(service.list(userId));
        }

        int days = 7;
        if ("14d".equals(range)) days = 14;
        else if ("30d".equals(range)) days = 30;

        LocalDateTime to = LocalDateTime.now(ZoneId.systemDefault());
        LocalDateTime from = to.minusDays(days);


        return Result.success(service.list(userId, from, to));
    }
}
