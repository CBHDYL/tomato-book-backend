package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.entity.PomodoroSession;
import com.cbh.tomatobook.entity.User;
import com.cbh.tomatobook.repository.PomodoroSessionRepository;
import com.cbh.tomatobook.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/pomodoro")
public class AdminPomodoroController {

    private final PomodoroSessionRepository sessionRepo;
    private final UserRepository userRepo;

    @Autowired
    public AdminPomodoroController(PomodoroSessionRepository sessionRepo,
                                   UserRepository userRepo) {
        this.sessionRepo = sessionRepo;
        this.userRepo = userRepo;
    }

    // -----------------------

    // -----------------------

    private LocalDateTime parseIso(String iso) {
        if (iso == null || iso.isBlank()) return null;

        return Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private String formatIso(LocalDateTime dt) {
        if (dt == null) return null;

        return dt.atZone(ZoneId.systemDefault()).toInstant().toString();
    }

    private int parseRangeDays(String range) {
        if (range == null || range.isBlank()) return -1;
        String r = range.trim().toLowerCase(Locale.ROOT);

        if (r.endsWith("d")) {
            try {
                return Integer.parseInt(r.substring(0, r.length() - 1));
            } catch (NumberFormatException ignored) {
                return 7;
            }
        }

        try {
            return Integer.parseInt(r);
        } catch (NumberFormatException ignored) {
            return 7;
        }
    }


    public static class AdminPomodoroRow {
        public Long id;
        public Long userId;
        public String username;
        public Long taskId;
        public String mode;
        public Integer minutes;
        public String startedAt;
        public String endedAt;
    }

    private AdminPomodoroRow toRow(PomodoroSession s, Map<Long, String> usernameMap) {
        AdminPomodoroRow row = new AdminPomodoroRow();
        row.id = s.getId();
        row.userId = s.getUserId();
        row.username = (s.getUserId() == null) ? null : usernameMap.get(s.getUserId());
        row.taskId = s.getTaskId();
        row.mode = s.getMode();
        row.minutes = s.getMinutes();

        row.startedAt = formatIso(s.getStartedAt());
        row.endedAt = formatIso(s.getEndedAt());
        return row;
    }

    
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(value = "page", required = false, defaultValue = "1") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "range", required = false) String range
    ) {
        int p = Math.max(1, page);
        int s = Math.min(200, Math.max(1, size));
        int days = parseRangeDays(range);

        List<PomodoroSession> sessions;
        long total;


        if (userId != null) {
            if (days > 0) {
                LocalDateTime to = LocalDateTime.now(ZoneId.systemDefault());
                LocalDateTime from = to.minusDays(days);


                List<PomodoroSession> all = sessionRepo.findByUserIdAndStartedAtBetween(userId, from, to);
                all.sort((a, b) -> {
                    if (a.getStartedAt() == null && b.getStartedAt() == null) return 0;
                    if (a.getStartedAt() == null) return 1;
                    if (b.getStartedAt() == null) return -1;
                    return b.getStartedAt().compareTo(a.getStartedAt());
                });

                total = all.size();
                int fromIdx = Math.min((p - 1) * s, all.size());
                int toIdx = Math.min(fromIdx + s, all.size());
                sessions = all.subList(fromIdx, toIdx);
            } else {

                List<PomodoroSession> all = sessionRepo.findByUserIdOrderByStartedAtDesc(userId);
                total = all.size();
                int fromIdx = Math.min((p - 1) * s, all.size());
                int toIdx = Math.min(fromIdx + s, all.size());
                sessions = all.subList(fromIdx, toIdx);
            }
        } else {

            Pageable pageable = PageRequest.of(p - 1, s, Sort.by(Sort.Direction.DESC, "startedAt"));
            Page<PomodoroSession> pageObj = sessionRepo.findAll(pageable);
            sessions = pageObj.getContent();
            total = pageObj.getTotalElements();


            if (days > 0) {
                LocalDateTime to = LocalDateTime.now(ZoneId.systemDefault());
                LocalDateTime from = to.minusDays(days);
                sessions = sessions.stream()
                        .filter(x -> x.getStartedAt() != null && !x.getStartedAt().isBefore(from) && !x.getStartedAt().isAfter(to))
                        .collect(Collectors.toList());

            }
        }


        Set<Long> userIds = sessions.stream()
                .map(PomodoroSession::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, String> usernameMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userRepo.findAllById(userIds);
            for (User u : users) {
                usernameMap.put(u.getId(), u.getUsername());
            }
        }

        List<AdminPomodoroRow> items = sessions.stream()
                .map(ses -> toRow(ses, usernameMap))
                .collect(Collectors.toList());

        Map<String, Object> res = new HashMap<>();
        res.put("items", items);
        res.put("page", p);
        res.put("size", s);
        res.put("total", total);

        return Result.success(res);
    }

    /**
     * DELETE /api/admin/pomodoro/{id}
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        if (id == null) return Result.error("Missing id");
        if (!sessionRepo.existsById(id)) return Result.error("Not found");
        sessionRepo.deleteById(id);
        return Result.success();
    }

    /**
     * POST /api/admin/pomodoro/batch-delete
     * body: [1,2,3]
     */
    @PostMapping("/batch-delete")
    public Result<Map<String, Object>> batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("Empty ids");
        }

        int requested = ids.size();
        int deleted = 0;
        for (Long id : ids) {
            if (id != null && sessionRepo.existsById(id)) {
                sessionRepo.deleteById(id);
                deleted++;
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("requested", requested);
        res.put("deleted", deleted);

        return Result.success(res);
    }
}
