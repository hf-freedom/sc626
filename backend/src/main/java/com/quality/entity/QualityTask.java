package com.quality.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QualityTask {
    private String id;
    private String sessionId;
    private Session session;
    private Integer priority;
    private String status;
    private String inspectorId;
    private String inspectorName;
    private LocalDateTime createTime;
    private LocalDateTime claimTime;
    private LocalDateTime completeTime;
    private Integer score;
    private String feedback;
}
