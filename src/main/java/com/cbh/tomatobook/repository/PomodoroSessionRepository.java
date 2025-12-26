package com.cbh.tomatobook.repository;

import com.cbh.tomatobook.entity.PomodoroSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface PomodoroSessionRepository
        extends JpaRepository<PomodoroSession, Long> {


    List<PomodoroSession> findByUserIdOrderByStartedAtDesc(Long userId);

    List<PomodoroSession> findByUserIdAndStartedAtBetween(
            Long userId,
            LocalDateTime from,
            LocalDateTime to
    );


    Page<PomodoroSession> findByUserIdOrderByStartedAtDesc(Long userId, Pageable pageable);

    Page<PomodoroSession> findByUserIdAndStartedAtBetween(
            Long userId,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );


    long countByStartedAtAfter(LocalDateTime time);
}
