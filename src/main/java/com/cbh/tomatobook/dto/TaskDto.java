package com.cbh.tomatobook.dto;

import lombok.Data;

import java.time.LocalDateTime;


@Data
public class TaskDto {
    private Long id;
    private String title;
    private String description;
    private String priority;
    private String category;
    private String status;
    private LocalDateTime deadline;
}
