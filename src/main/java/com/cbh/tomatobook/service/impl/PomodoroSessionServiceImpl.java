package com.cbh.tomatobook.service.impl;

import com.cbh.tomatobook.dto.PomodoroSessionDto;
import com.cbh.tomatobook.entity.PomodoroSession;
import com.cbh.tomatobook.repository.PomodoroSessionRepository;
import com.cbh.tomatobook.service.PomodoroSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class PomodoroSessionServiceImpl implements PomodoroSessionService {

    @Autowired
    private PomodoroSessionRepository repository;

    private LocalDateTime parseIso(String iso) {
        if (iso == null || iso.isBlank()) return null;

        return Instant.parse(iso).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    private String formatIso(LocalDateTime dt) {
        if (dt == null) return null;

        return dt.atZone(ZoneId.systemDefault()).toInstant().toString();
    }

    @Override
    public PomodoroSession create(Long userId, PomodoroSessionDto dto) {
        PomodoroSession s = new PomodoroSession();
        s.setUserId(userId);
        s.setTaskId(dto.getTaskId());
        s.setMode(dto.getMode());
        s.setMinutes(dto.getMinutes());

        LocalDateTime started = parseIso(dto.getStartedAt());
        LocalDateTime ended = parseIso(dto.getEndedAt());


        if (started == null || ended == null) {
            throw new IllegalArgumentException("startedAt/endedAt is required (ISO string).");
        }

        s.setStartedAt(started);
        s.setEndedAt(ended);

        return repository.save(s);
    }

    @Override
    public List<PomodoroSessionDto> list(Long userId, LocalDateTime from, LocalDateTime to) {
        return repository.findByUserIdAndStartedAtBetween(userId, from, to)
                .stream()
                .sorted((a, b) -> b.getStartedAt().compareTo(a.getStartedAt()))
                .map(this::toDto)
                .toList();
    }

    private PomodoroSessionDto toDto(PomodoroSession s) {
        PomodoroSessionDto dto = new PomodoroSessionDto();
        dto.setId(s.getId());
        dto.setTaskId(s.getTaskId());
        dto.setMode(s.getMode());
        dto.setMinutes(s.getMinutes());
        dto.setStartedAt(formatIso(s.getStartedAt()));
        dto.setEndedAt(formatIso(s.getEndedAt()));
        return dto;
    }
    @Override
    public List<PomodoroSessionDto> list(Long userId) {
        return repository.findByUserIdOrderByStartedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .toList();
    }

}
