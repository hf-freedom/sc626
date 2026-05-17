package com.quality.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Notification {
    private String id;
    private String userId;
    private String userName;
    private String type;
    private String content;
    private Boolean read;
    private LocalDateTime createTime;
}
