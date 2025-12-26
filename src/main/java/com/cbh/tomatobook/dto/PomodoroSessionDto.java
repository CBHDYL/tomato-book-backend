package com.cbh.tomatobook.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PomodoroSessionDto {
    private Long id;
    private Long taskId;
    private String mode;
    private Integer minutes;


    private String startedAt;
    private String endedAt;
}
