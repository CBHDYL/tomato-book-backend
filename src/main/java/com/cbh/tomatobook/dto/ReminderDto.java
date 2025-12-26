package com.cbh.tomatobook.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReminderDto {
    private Long userid;
    private Long taskid;
    private String title;
    private String priority;
    private String status;
    private LocalDateTime deadline;
}
