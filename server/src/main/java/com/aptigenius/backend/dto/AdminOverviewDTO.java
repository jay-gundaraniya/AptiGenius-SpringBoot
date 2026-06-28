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
public class AdminOverviewDTO {
    private Integer totalStudents;
    private Long totalQuestions;
    private Long totalResults;
    private Map<String, Object> weakestTopic;
    private List<Integer> weeklyActivity;
    private Map<String, Integer> distribution;
}
