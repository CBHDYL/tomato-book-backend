package com.cbh.tomatobook.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationDto {
    private Long taskId;
    private String title;
    private String priority;
    private LocalDateTime deadline;

    private Double score;
    private List<String> reasons;
    private Integer suggestedPomodoros;
}
