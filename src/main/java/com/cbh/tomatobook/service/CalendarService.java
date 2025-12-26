package com.cbh.tomatobook.service;

import com.cbh.tomatobook.entity.Task;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public interface CalendarService {
    List<Task> getTasksByUserAndDeadlineBetween(Long userId,
                                                LocalDateTime start,
                                                LocalDateTime end);

    List<Task> getReminderTasks(Long userId,
                                LocalDateTime start,
                                LocalDateTime end);
}
