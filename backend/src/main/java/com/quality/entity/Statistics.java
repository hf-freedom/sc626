package com.quality.entity;

import lombok.Data;

@Data
public class Statistics {
    private String customerServiceId;
    private String customerServiceName;
    private Integer totalTasks;
    private Integer lowScoreCount;
    private Double lowScoreRate;
    private Integer rectificationCount;
    private Integer completedRectificationCount;
    private Double rectificationCompletionRate;
    private Integer complaintCount;
    private Double complaintAssociationRate;
    private String trainingSuggestion;
}
