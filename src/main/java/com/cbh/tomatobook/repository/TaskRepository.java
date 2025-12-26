package com.cbh.tomatobook.repository;

import com.cbh.tomatobook.entity.Task;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserId(Long userId);

    List<Task> findByUserIdAndStatus(Long userId, String status);

    List<Task> findByUserIdAndPriority(Long userId, String priority);

    Page<Task> findByUserId(Long userId, Pageable pageable);

    Page<Task> findByUserIdAndStatus(Long userId, String status, Pageable pageable);

    Page<Task> findByUserIdAndPriority(Long userId, String priority, Pageable pageable);

    Page<Task> findByUserIdAndStatusAndPriority(Long userId, String status, String priority, Pageable pageable);


    Page<Task> findByStatus(String status, Pageable pageable);
    Page<Task> findByPriority(String priority, Pageable pageable);
    Page<Task> findByStatusAndPriority(String status, String priority, Pageable pageable);
}
