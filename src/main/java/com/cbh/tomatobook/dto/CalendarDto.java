package com.cbh.tomatobook.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CalendarDto {
    private Long userid;
    private String title;
    private String priority;
    private String status;
    private LocalDateTime deadline;
}
