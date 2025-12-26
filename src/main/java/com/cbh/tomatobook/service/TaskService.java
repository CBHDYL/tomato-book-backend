package com.cbh.tomatobook.service;

import com.cbh.tomatobook.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface TaskService {
     Task createTask(Task task);

     List<Task> getTasksByUser(Long userId);

     Optional<Task> getTaskById(Long taskId);

     void deleteTask(Long id);

     Task updateTask(Task task);

     List<Task> findByUserIdAndStatus(Long userId, String status);

     List<Task> findByUserIdAndPriority(Long userId, String priority);


     Page<Task> getTasksPage(Long userId, String status, String priority, Pageable pageable);


     int deleteTasksBatch(Long userId, List<Long> ids);


     int updateStatusBatch(Long userId, List<Long> ids, String status);
     public List<Task> createTasksBatch(List<Task> tasks);
}
