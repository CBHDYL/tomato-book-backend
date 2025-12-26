package com.cbh.tomatobook.repository;
import com.cbh.tomatobook.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CalendarRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserIdAndDeadlineBetween(Long userId,
                                              LocalDateTime start,
                                              LocalDateTime end);
    List<Task> findByUserIdAndReminderEnabledIsTrueAndReminderTimeBetween(
            Long userId,
            LocalDateTime start,
            LocalDateTime end);

}
