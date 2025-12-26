package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.entity.Task;
import com.cbh.tomatobook.repository.TaskRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/tasks")
public class AdminTaskController {

    private final TaskRepository taskRepository;

    @Autowired
    public AdminTaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @GetMapping
    public ResponseEntity<Result<Page<Task>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));

        Page<Task> data;


        if (userId != null) {
            boolean hasStatus = status != null && !status.isBlank();
            boolean hasPriority = priority != null && !priority.isBlank();

            if (hasStatus && hasPriority) {
                data = taskRepository.findByUserIdAndStatusAndPriority(userId, status, priority, pageable);
            } else if (hasStatus) {
                data = taskRepository.findByUserIdAndStatus(userId, status, pageable);
            } else if (hasPriority) {
                data = taskRepository.findByUserIdAndPriority(userId, priority, pageable);
            } else {
                data = taskRepository.findByUserId(userId, pageable);
            }
        } else {

            boolean hasStatus = status != null && !status.isBlank();
            boolean hasPriority = priority != null && !priority.isBlank();

            if (hasStatus && hasPriority) {
                data = taskRepository.findByStatusAndPriority(status, priority, pageable);
            } else if (hasStatus) {
                data = taskRepository.findByStatus(status, pageable);
            } else if (hasPriority) {
                data = taskRepository.findByPriority(priority, pageable);
            } else {
                data = taskRepository.findAll(pageable);
            }
        }

        return ResponseEntity.ok(Result.success(data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Result<?>> deleteOne(@PathVariable Long id) {
        if (!taskRepository.existsById(id)) {
            return ResponseEntity.status(404).body(Result.error("Task not found"));
        }
        taskRepository.deleteById(id);
        return ResponseEntity.ok(Result.success());
    }

    @PostMapping("/batch-delete")
    public ResponseEntity<Result<?>> batchDelete(@RequestBody BatchDeleteReq req) {
        if (req.getIds() == null || req.getIds().isEmpty()) {
            return ResponseEntity.badRequest().body(Result.error("ids is required"));
        }
        taskRepository.deleteAllByIdInBatch(req.getIds());
        return ResponseEntity.ok(Result.success());
    }

    @Data
    public static class BatchDeleteReq {
        private List<Long> ids;
    }
}
