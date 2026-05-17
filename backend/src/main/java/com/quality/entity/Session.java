package com.quality.entity;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Session {
    private String id;
    private String customerServiceId;
    private String customerServiceName;
    private String customerId;
    private String customerName;
    private List<String> messages = new ArrayList<>();
    private Integer duration;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Boolean hasComplaint = false;
    private String complaintKeywords;
}
