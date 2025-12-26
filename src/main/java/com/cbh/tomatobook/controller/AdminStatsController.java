package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.repository.PomodoroSessionRepository;
import com.cbh.tomatobook.repository.TaskRepository;
import com.cbh.tomatobook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PomodoroSessionRepository pomodoroRepository;

    @Autowired
    public AdminStatsController(UserRepository userRepository,
                                TaskRepository taskRepository,
                                PomodoroSessionRepository pomodoroRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.pomodoroRepository = pomodoroRepository;
    }

    // ✅ GET /api/admin/stats
    @GetMapping
    public ResponseEntity<Result<Map<String, Object>>> stats() {
        Map<String, Object> res = new HashMap<>();

        res.put("totalUsers", userRepository.count());
        res.put("totalTasks", taskRepository.count());
        res.put("totalPomodoroSessions", pomodoroRepository.count());

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        long last7DaysPomodoro = pomodoroRepository.countByStartedAtAfter(sevenDaysAgo);

        res.put("pomodoroLast7Days", last7DaysPomodoro);

        return ResponseEntity.ok(Result.success(res));
    }
}
