package com.aptigenius.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIReadinessDTO {
    private String readinessLevel;
    private Integer readinessScore;
    private Integer confidence;
    private Integer avgScore;
    private Integer avgAccuracy;
    private Integer testCount;
    private String improvementTrend;
    private List<String> strengths;
    private List<String> weaknesses;
    private List<Map<String, Object>> topicPerformance;
    private List<String> recommendations;
}
