package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.dto.TaskDto;
import com.cbh.tomatobook.entity.Task;
import com.cbh.tomatobook.entity.User;
import com.cbh.tomatobook.security.LoginUser;
import com.cbh.tomatobook.service.TaskService;
import com.cbh.tomatobook.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserService userService;

    @Autowired
    public TaskController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    private LocalDateTime parseLocalDateTime(Object v) {
        if (v == null) return null;
        if (v instanceof String s) return LocalDateTime.parse(s);
        throw new IllegalArgumentException("Invalid datetime format");
    }


    private User currentUser(Authentication authentication) {
        if (authentication == null) throw new RuntimeException("Unauthenticated");

        Object principal = authentication.getPrincipal();
        if (principal instanceof LoginUser loginUser) {
            return loginUser.getUser();
        }


        String username = authentication.getName();
        return userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
    }

    @PostMapping
    public ResponseEntity<Result<?>> createTask(Authentication authentication,
                                                @RequestBody Task task) {

        User user = currentUser(authentication);
        task.setUserId(user.getId());


        if (task.getDescription() == null) task.setDescription("");
        if (task.getPriority() == null) task.setPriority("medium");
        if (task.getStatus() == null) task.setStatus("active");


        Task saved = taskService.createTask(task);
        log.info("Create task: {}", saved);

        TaskDto dto = new TaskDto();
        BeanUtils.copyProperties(saved, dto);

        return ResponseEntity.ok(Result.success(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<TaskDto>> getTaskById(Authentication authentication,
                                                       @PathVariable Long id) {
        User user = currentUser(authentication);

        Optional<Task> taskOpt = taskService.getTaskById(id);
        if (taskOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Result.error("Task not found"));
        }

        Task task = taskOpt.get();
        if (!task.getUserId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Result.error("Forbidden"));
        }

        TaskDto dto = new TaskDto();
        BeanUtils.copyProperties(task, dto);
        return ResponseEntity.ok(Result.success(dto));
    }

    @GetMapping
    public ResponseEntity<Result<List<TaskDto>>> getMyTasks(Authentication authentication) {
        User user = currentUser(authentication);
        Long userId = user.getId();

        List<Task> tasks = taskService.getTasksByUser(userId);
        List<TaskDto> dtoList = tasks.stream().map(task -> {
            TaskDto dto = new TaskDto();
            BeanUtils.copyProperties(task, dto);
            return dto;
        }).toList();

        return ResponseEntity.ok(Result.success(dtoList));
    }


    @GetMapping("/page")
    public ResponseEntity<Result<Map<String, Object>>> getMyTasksPage(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createTime,desc") String sort,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority
    ) {
        User user = currentUser(authentication);
        Long userId = user.getId();

        String[] parts = sort.split(",");
        String sortField = parts.length > 0 && !parts[0].isBlank() ? parts[0] : "createTime";
        Sort.Direction dir = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1]))
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(dir, sortField)
        );

        Page<Task> taskPage = taskService.getTasksPage(userId, status, priority, pageable);

        List<TaskDto> items = taskPage.getContent().stream().map(t -> {
            TaskDto dto = new TaskDto();
            BeanUtils.copyProperties(t, dto);
            return dto;
        }).toList();

        Map<String, Object> payload = new HashMap<>();
        payload.put("items", items);
        payload.put("page", taskPage.getNumber());
        payload.put("size", taskPage.getSize());
        payload.put("totalElements", taskPage.getTotalElements());
        payload.put("totalPages", taskPage.getTotalPages());
        payload.put("hasNext", taskPage.hasNext());
        payload.put("hasPrevious", taskPage.hasPrevious());

        return ResponseEntity.ok(Result.success(payload));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Result<?>> updateTask(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Map<String, Object> patch
    ) {
        User user = currentUser(authentication);

        Task existing = taskService.getTaskById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!existing.getUserId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Result.error("Forbidden"));
        }

        if (patch.containsKey("title")) existing.setTitle((String) patch.get("title"));
        if (patch.containsKey("description")) existing.setDescription((String) patch.get("description"));
        if (patch.containsKey("priority")) existing.setPriority((String) patch.get("priority"));
        if (patch.containsKey("status")) existing.setStatus((String) patch.get("status"));

        if (patch.containsKey("deadline")) {
            existing.setDeadline(parseLocalDateTime(patch.get("deadline")));
        }

        Task saved = taskService.updateTask(existing);

        TaskDto dto = new TaskDto();
        BeanUtils.copyProperties(saved, dto);

        return ResponseEntity.ok(Result.success(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Result<?>> deleteTask(Authentication authentication,
                                                @PathVariable Long id) {
        User user = currentUser(authentication);

        Optional<Task> taskOpt = taskService.getTaskById(id);
        if (taskOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Result.error("Task not found"));
        }

        Task task = taskOpt.get();
        if (!task.getUserId().equals(user.getId())) {
            return ResponseEntity.status(403).body(Result.error("Forbidden"));
        }

        taskService.deleteTask(id);
        log.info("Delete task: {}", id);
        return ResponseEntity.ok(Result.success());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<Result<List<TaskDto>>> getTasksByStatus(Authentication authentication,
                                                                  @PathVariable String status) {
        User user = currentUser(authentication);
        Long userId = user.getId();

        List<Task> tasks = taskService.findByUserIdAndStatus(userId, status);
        List<TaskDto> dtoList = tasks.stream().map(task -> {
            TaskDto dto = new TaskDto();
            BeanUtils.copyProperties(task, dto);
            return dto;
        }).toList();

        return ResponseEntity.ok(Result.success(dtoList));
    }

    @GetMapping("/priority/{priority}")
    public ResponseEntity<Result<List<TaskDto>>> getTasksByPriority(Authentication authentication,
                                                                    @PathVariable String priority) {
        User user = currentUser(authentication);
        Long userId = user.getId();

        List<Task> tasks = taskService.findByUserIdAndPriority(userId, priority);
        List<TaskDto> dtoList = tasks.stream().map(task -> {
            TaskDto dto = new TaskDto();
            BeanUtils.copyProperties(task, dto);
            return dto;
        }).toList();

        return ResponseEntity.ok(Result.success(dtoList));
    }


    @PostMapping("/bulk-delete")
    public ResponseEntity<Result<Map<String, Object>>> bulkDelete(
            Authentication authentication,
            @RequestBody List<Long> ids
    ) {
        User user = currentUser(authentication);
        Long userId = user.getId();

        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest().body(Result.error("Empty ids"));
        }

        int deleted = taskService.deleteTasksBatch(userId, ids);

        Map<String, Object> res = new HashMap<>();
        res.put("requested", ids.size());
        res.put("deleted", deleted);

        return ResponseEntity.ok(Result.success(res));
    }


    @PostMapping("/bulk-status")
    public ResponseEntity<Result<Map<String, Object>>> bulkStatus(
            Authentication authentication,
            @RequestBody Map<String, Object> body
    ) {
        User user = currentUser(authentication);
        Long userId = user.getId();

        Object idsObj = body.get("ids");
        Object statusObj = body.get("status");
        if (!(idsObj instanceof List<?> idsRaw) || !(statusObj instanceof String status)) {
            return ResponseEntity.badRequest().body(Result.error("Invalid body"));
        }

        List<Long> ids = idsRaw.stream()
                .map(x -> Long.valueOf(String.valueOf(x)))
                .toList();

        int updated = taskService.updateStatusBatch(userId, ids, status);

        Map<String, Object> res = new HashMap<>();
        res.put("requested", ids.size());
        res.put("updated", updated);

        return ResponseEntity.ok(Result.success(res));
    }
}
