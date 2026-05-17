package com.quality.entity;

import lombok.Data;
import java.util.List;

@Data
public class QualityRule {
    private String id;
    private String name;
    private Integer scoreThreshold;
    private List<String> complaintKeywords;
    private Integer durationThreshold;
    private Integer lowScoreThreshold;
    private Boolean enabled;
}
