package com.cbh.tomatobook.service;

import com.cbh.tomatobook.dto.RecommendationsResponseDto;

public interface InsightService {
    RecommendationsResponseDto recommendTop3(Long userId, String range);
}
