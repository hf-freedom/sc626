package com.quality.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RectificationTask {
    private String id;
    private String qualityTaskId;
    private String sessionId;
    private String customerServiceId;
    private String customerServiceName;
    private String status;
    private String explanation;
    private String reviewResult;
    private String reviewerId;
    private String reviewerName;
    private LocalDateTime createTime;
    private LocalDateTime submitTime;
    private LocalDateTime reviewTime;
}
