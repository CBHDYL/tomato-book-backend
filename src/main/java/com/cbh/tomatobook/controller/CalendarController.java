package com.cbh.tomatobook.controller;

import com.cbh.tomatobook.dto.Result;
import com.cbh.tomatobook.dto.CalendarDto;
import com.cbh.tomatobook.dto.ReminderDto;
import com.cbh.tomatobook.entity.Task;
import com.cbh.tomatobook.security.LoginUser;
import com.cbh.tomatobook.service.CalendarService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarService calendarService;

    @Autowired
    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }


    @GetMapping("/tasks")
    public ResponseEntity<Result<List<CalendarDto>>> getTasksForCalendar(
            @AuthenticationPrincipal LoginUser loginUser,
            @RequestParam String startDate,
            @RequestParam String endDate
    ) {
        Long userId = loginUser.getId();
        log.info("Get calendar tasks for user {} from {} to {}", userId, startDate, endDate);

        LocalDateTime startDateTime = LocalDate.parse(startDate).atStartOfDay();
        LocalDateTime endDateTime = LocalDate.parse(endDate).plusDays(1).atStartOfDay().minusNanos(1);

        List<Task> tasks = calendarService.getTasksByUserAndDeadlineBetween(userId, startDateTime, endDateTime);

        List<CalendarDto> dtoList = tasks.stream().map(task -> {
            CalendarDto dto = new CalendarDto();
            BeanUtils.copyProperties(task, dto);
            return dto;
        }).toList();

        return ResponseEntity.ok(Result.success(dtoList));
    }


    @GetMapping("/reminders")
    public ResponseEntity<Result<List<ReminderDto>>> getUpcomingReminders(
            @AuthenticationPrincipal LoginUser loginUser,
            @RequestParam(required = false) Integer days
    ) {
        Long userId = loginUser.getId();
        if (days == null || days <= 0) {
            days = 7;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = now.plusDays(days);

        log.info("Get reminder tasks for user {} between {} and {}", userId, now, end);

        List<Task> tasks = calendarService.getReminderTasks(userId, now, end);

        List<ReminderDto> dtoList = tasks.stream().map(task -> {
            ReminderDto dto = new ReminderDto();
            BeanUtils.copyProperties(task, dto);
            return dto;
        }).toList();

        return ResponseEntity.ok(Result.success(dtoList));
    }
}
