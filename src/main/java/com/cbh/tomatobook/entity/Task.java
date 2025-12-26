package com.cbh.tomatobook.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "task" )
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 64)
    private String title;
    @Column(nullable = false, length = 500)
    private String description;
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false, length = 20)
    private String priority;
    @Column(nullable = false)
    private String status;
    @Column
    private LocalDateTime deadline;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;
    @Column(nullable = false)
    private LocalDateTime updateTime;
    @Column
    private Boolean reminderEnabled;
    @Column
    private LocalDateTime reminderTime;
    @PrePersist
    protected void prePersist() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    @PreUpdate
    protected void preUpdate() {
        updateTime = LocalDateTime.now();
    }


}
