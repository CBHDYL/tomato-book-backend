package com.cbh.tomatobook.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationsResponseDto {
    private LocalDateTime generatedAt;
    private String range;
    private List<RecommendationDto> recommendations;
}
