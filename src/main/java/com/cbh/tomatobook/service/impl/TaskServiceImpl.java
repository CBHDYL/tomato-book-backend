package com.cbh.tomatobook.service.impl;

import com.cbh.tomatobook.entity.Task;
import com.cbh.tomatobook.repository.TaskRepository;
import com.cbh.tomatobook.service.TaskService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TaskServiceImpl implements TaskService {
    private final TaskRepository taskRepository;

    @Autowired
    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public Task createTask(Task task) {
        return taskRepository.save(task);
    }

    @Override
    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Override
    public List<Task> getTasksByUser(Long userId) {
        return taskRepository.findByUserId(userId);
    }

    @Override
    public void deleteTask(Long id) {
        taskRepository.deleteById(id);
    }

    @Override
    public Task updateTask(Task task) {
        return taskRepository.save(task);
    }

    @Override
    public List<Task> findByUserIdAndStatus(Long userId, String status) {
        return taskRepository.findByUserIdAndStatus(userId, status);
    }

    @Override
    public List<Task> findByUserIdAndPriority(Long userId, String priority) {
        return taskRepository.findByUserIdAndPriority(userId, priority);
    }

    @Override
    public Page<Task> getTasksPage(Long userId, String status, String priority, Pageable pageable) {
        if (status != null && !status.isBlank() && priority != null && !priority.isBlank()) {
            return taskRepository.findByUserIdAndStatusAndPriority(userId, status, priority, pageable);
        }
        if (status != null && !status.isBlank()) {
            return taskRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        if (priority != null && !priority.isBlank()) {
            return taskRepository.findByUserIdAndPriority(userId, priority, pageable);
        }
        return taskRepository.findByUserId(userId, pageable);
    }

    @Override
    @Transactional
    public List<Task> createTasksBatch(List<Task> tasks) {
        return taskRepository.saveAll(tasks);
    }

    @Override
    @Transactional
    public int deleteTasksBatch(Long userId, List<Long> ids) {
        List<Task> tasks = taskRepository.findAllById(ids)
                .stream()
                .filter(t -> t.getUserId().equals(userId))
                .toList();

        taskRepository.deleteAllInBatch(tasks);
        return tasks.size();
    }

    @Override
    @Transactional
    public int updateStatusBatch(Long userId, List<Long> ids, String status) {
        List<Task> tasks = taskRepository.findAllById(ids)
                .stream()
                .filter(t -> t.getUserId().equals(userId))
                .toList();

        for (Task t : tasks) {
            t.setStatus(status);
        }

        taskRepository.saveAll(tasks);
        return tasks.size();
    }
}
