package com.cbh.tomatobook.service.impl;

import com.cbh.tomatobook.dto.RecommendationDto;
import com.cbh.tomatobook.dto.RecommendationsResponseDto;
import com.cbh.tomatobook.entity.PomodoroSession;
import com.cbh.tomatobook.entity.Task;
import com.cbh.tomatobook.repository.PomodoroSessionRepository;
import com.cbh.tomatobook.service.InsightService;
import com.cbh.tomatobook.service.TaskService;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.cbh.tomatobook.ai.PythonAiClient;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InsightServiceImpl implements InsightService {

    private final TaskService taskService;
    private final PomodoroSessionRepository sessionRepo;
    private final PythonAiClient pythonAiClient;
    private final ObjectMapper objectMapper;

    public InsightServiceImpl(TaskService taskService,
                              PomodoroSessionRepository sessionRepo,
                              PythonAiClient pythonAiClient,
                              ObjectMapper objectMapper) {
        this.taskService = taskService;
        this.sessionRepo = sessionRepo;
        this.pythonAiClient = pythonAiClient;
        this.objectMapper = objectMapper;
    }
    @Override
    public RecommendationsResponseDto recommendTop3(Long userId, String range) {
        int days = parseRangeDays(range);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.minusDays(days);


        List<Task> all = taskService.getTasksByUser(userId);
        List<Task> activeTasks = all.stream()
                .filter(t -> isActive(t.getStatus()))
                .collect(Collectors.toList());

        if (activeTasks.isEmpty()) {
            return new RecommendationsResponseDto(now, range, List.of());
        }


        List<PomodoroSession> sessions = sessionRepo.findByUserIdAndStartedAtBetween(userId, from, now);
        List<PomodoroSession> focusSessions = sessions.stream()
                .filter(s -> s.getTaskId() != null)
                .filter(s -> s.getMode() != null && s.getMode().equalsIgnoreCase("focus"))
                .collect(Collectors.toList());


        Map<Long, Integer> focusMinutes7d = new HashMap<>();
        Map<Long, LocalDateTime> lastFocusAt = new HashMap<>();

        for (PomodoroSession s : focusSessions) {
            Long taskId = s.getTaskId();
            int mins = (s.getMinutes() == null ? 0 : s.getMinutes());
            focusMinutes7d.put(taskId, focusMinutes7d.getOrDefault(taskId, 0) + mins);

            LocalDateTime st = s.getStartedAt();
            if (st != null) {
                LocalDateTime prev = lastFocusAt.get(taskId);
                if (prev == null || st.isAfter(prev)) {
                    lastFocusAt.put(taskId, st);
                }
            }
        }


        List<Scored> scored = new ArrayList<>();
        for (Task t : activeTasks) {
            Long taskId = t.getId();
            int focusMins = focusMinutes7d.getOrDefault(taskId, 0);
            LocalDateTime last = lastFocusAt.get(taskId);

            ScoreResult sr = scoreTask(now, t, focusMins, last);
            scored.add(new Scored(t, sr));
        }

        scored.sort((a, b) -> Double.compare(b.sr.score, a.sr.score));

        List<RecommendationDto> top3 = scored.stream()
                .limit(3)
                .map(x -> new RecommendationDto(
                        x.task.getId(),
                        x.task.getTitle(),
                        x.task.getPriority(),
                        x.task.getDeadline(),
                        round3(x.sr.score),
                        x.sr.reasons,
                        x.sr.suggestedPomodoros
                ))
                .collect(Collectors.toList());

        return new RecommendationsResponseDto(now, range, top3);
    }

    // -----------------------
    // scoring
    // -----------------------
    private static class ScoreResult {
        double score;
        List<String> reasons;
        int suggestedPomodoros;

        ScoreResult(double score, List<String> reasons, int suggestedPomodoros) {
            this.score = score;
            this.reasons = reasons;
            this.suggestedPomodoros = suggestedPomodoros;
        }
    }

    private static class Scored {
        Task task;
        ScoreResult sr;

        Scored(Task task, ScoreResult sr) {
            this.task = task;
            this.sr = sr;
        }
    }

    private ScoreResult scoreTask(LocalDateTime now, Task t, int focusMinutesInRange, LocalDateTime lastFocus) {
        List<String> reasons = new ArrayList<>();

        String pr = safeLower(t.getPriority());
        double prScore = switch (pr) {
            case "high" -> 1.8;
            case "medium" -> 1.2;
            default -> 0.8;
        };
        if ("high".equals(pr)) reasons.add("High priority");

        // deadline / overdue / due soon
        double dueScore = 0.2;
        boolean overdue = false;
        double dueInHours = 9999;

        if (t.getDeadline() != null) {
            dueInHours = Duration.between(now, t.getDeadline()).toMinutes() / 60.0;
            if (dueInHours < 0) {
                overdue = true;
                dueScore = 2.2;
                reasons.add("Overdue");
            } else {

                dueScore = clamp(2.0 - (dueInHours / 84.0), 0.2, 2.0);
                if (dueInHours <= 24) {
                    reasons.add("Due soon");
                } else if (dueInHours <= 72) {
                    reasons.add("Due in a few days");
                }
            }
        }


        double investBoost;
        if (focusMinutesInRange < 25) {
            investBoost = 1.2;
            reasons.add("Low focus time");
        } else if (focusMinutesInRange < 60) {
            investBoost = 0.7;
            reasons.add("Needs more focus");
        } else {
            investBoost = 0.15;
        }


        double staleBoost = 0.0;
        if (lastFocus == null) {
            staleBoost = 0.9;
            reasons.add("Not touched recently");
        } else {
            long days = Duration.between(lastFocus, now).toDays();
            if (days >= 7) {
                staleBoost = 0.9;
                reasons.add("Not touched recently");
            } else if (days >= 3) {
                staleBoost = 0.4;
            }
        }


        double prWeight = switch (pr) {
            case "high" -> 1.35;
            case "medium" -> 1.0;
            default -> 0.85;
        };

        double score = (dueScore + prScore + investBoost + staleBoost) * prWeight;


        int sug = 1;
        if (focusMinutesInRange < 25) sug += 2;
        if ("high".equals(pr)) sug += 1;
        if (!overdue && dueInHours <= 24) sug += 1;
        if (overdue) sug += 1;
        sug = (int) clamp(sug, 1, 6);


        List<String> uniq = dedupKeepOrder(reasons).stream().limit(3).toList();

        return new ScoreResult(score, uniq, sug);
    }

    // -----------------------
    // helpers
    // -----------------------
    private int parseRangeDays(String range) {
        if (range == null || range.isBlank()) return 7;
        String r = range.trim().toLowerCase(Locale.ROOT);

        if (r.endsWith("d")) {
            try {
                return Integer.parseInt(r.substring(0, r.length() - 1));
            } catch (NumberFormatException ignored) {
                return 7;
            }
        }
        return 7;
    }

    private boolean isActive(String status) {
        if (status == null) return true;
        String s = status.trim().toLowerCase(Locale.ROOT);

        return !(s.equals("done") || s.equals("completed") || s.equals("complete"));
    }

    private String safeLower(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    private double clamp(double x, double lo, double hi) {
        return Math.max(lo, Math.min(hi, x));
    }

    private double round3(double x) {
        return Math.round(x * 1000.0) / 1000.0;
    }

    private List<String> dedupKeepOrder(List<String> xs) {
        LinkedHashSet<String> set = new LinkedHashSet<>(xs);
        return new ArrayList<>(set);
    }


    public RecommendationsResponseDto recommendTop3Ai(Long userId, String range) {
        int days = parseRangeDays(range);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime from = now.minusDays(days);

        // 1) tasks
        List<Task> all = taskService.getTasksByUser(userId);

        // 2) sessions within range (same as your rules)
        List<PomodoroSession> sessions = sessionRepo.findByUserIdAndStartedAtBetween(userId, from, now);

        // 3) build payload (Map) for python
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId);
        payload.put("range", range);
        payload.put("now", now.toString()); // ISO-like; python accepts

        List<Map<String, Object>> tasksJson = new ArrayList<>();
        for (Task t : all) {
            Map<String, Object> tj = new HashMap<>();
            tj.put("id", t.getId());
            tj.put("title", t.getTitle());
            tj.put("priority", t.getPriority());
            tj.put("deadline", t.getDeadline() == null ? null : t.getDeadline().toString());
            tj.put("status", t.getStatus() == null ? "active" : t.getStatus());
            tasksJson.add(tj);
        }
        payload.put("tasks", tasksJson);

        List<Map<String, Object>> sessionsJson = new ArrayList<>();
        for (PomodoroSession s : sessions) {
            Map<String, Object> sj = new HashMap<>();
            sj.put("taskId", s.getTaskId());
            sj.put("mode", s.getMode());
            sj.put("minutes", s.getMinutes() == null ? 0 : s.getMinutes());
            sj.put("startedAt", s.getStartedAt() == null ? null : s.getStartedAt().toString());
            sessionsJson.add(sj);
        }
        payload.put("sessions", sessionsJson);

        try {
            String raw = pythonAiClient.postRecommendations(payload);
            if (raw == null || raw.isBlank()) {
                // fallback
                return recommendTop3(userId, range);
            }

            // 4) parse python response -> RecommendationsResponseDto
            JsonNode root = objectMapper.readTree(raw);
            String generatedAt = root.path("generatedAt").asText(now.toString());
            String r = root.path("range").asText(range);

            List<RecommendationDto> recs = new ArrayList<>();
            for (JsonNode it : root.path("recommendations")) {
                RecommendationDto dto = new RecommendationDto(
                        it.path("taskId").asLong(),
                        it.path("title").asText(),
                        it.path("priority").asText(),
                        it.path("deadline").isNull() ? null : LocalDateTime.parse(it.path("deadline").asText()),
                        it.path("score").asDouble(),
                        objectMapper.convertValue(it.path("reasons"), List.class),
                        it.path("suggestedPomodoros").asInt()
                );
                recs.add(dto);
            }

            return new RecommendationsResponseDto(LocalDateTime.parse(generatedAt), r, recs);
        } catch (Exception e) {

            return recommendTop3(userId, range);
        }
    }
}
