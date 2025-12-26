package com.cbh.tomatobook.service.impl;

import com.cbh.tomatobook.repository.CalendarRepository;
import com.cbh.tomatobook.service.CalendarService;

import com.cbh.tomatobook.entity.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CalendarServiceImpl implements CalendarService {
    private final CalendarRepository calendarRepository;

    @Autowired
    public CalendarServiceImpl(CalendarRepository calendarRepository) {
        this.calendarRepository = calendarRepository;
    }

    @Override
    public List<Task> getTasksByUserAndDeadlineBetween(Long userId,
                                                       LocalDateTime start,
                                                       LocalDateTime end) {
        return calendarRepository.findByUserIdAndDeadlineBetween(userId, start, end);
    }

    @Override
    public List<Task> getReminderTasks(Long userId,
                                       LocalDateTime start,
                                       LocalDateTime end) {
        return calendarRepository.findByUserIdAndReminderEnabledIsTrueAndReminderTimeBetween(
                userId, start, end
        );
    }
}