package com.cbh.tomatobook.service;

import com.cbh.tomatobook.dto.PomodoroSessionDto;
import com.cbh.tomatobook.entity.PomodoroSession;

import java.time.LocalDateTime;
import java.util.List;

public interface PomodoroSessionService {

    PomodoroSession create(Long userId, PomodoroSessionDto dto);

    List<PomodoroSessionDto> list(Long userId, LocalDateTime from, LocalDateTime to);
    List<PomodoroSessionDto> list(Long userId);

}