package com.quality.service;

import com.quality.entity.RectificationTask;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduledTaskService {

    @Autowired
    private QualityService qualityService;

    @Scheduled(fixedRate = 3600000)
    public void checkIncompleteRectifications() {
        List<RectificationTask> incomplete = qualityService.getIncompleteRectifications();
        if (!incomplete.isEmpty()) {
            long pendingSubmit = incomplete.stream().filter(t -> "PENDING_SUBMIT".equals(t.getStatus())).count();
            long pendingReview = incomplete.stream().filter(t -> "PENDING_REVIEW".equals(t.getStatus())).count();
            
            qualityService.createNotification("admin", "主管", "REMINDER",
                    String.format("定时提醒：当前有 %d 个未完成的整改任务（待提交：%d，待复核：%d），请督促处理",
                            incomplete.size(), pendingSubmit, pendingReview));
            
            for (RectificationTask task : incomplete) {
                if ("PENDING_SUBMIT".equals(task.getStatus())) {
                    qualityService.createNotification(task.getCustomerServiceId(), task.getCustomerServiceName(),
                            "RECTIFICATION", "您有一个待提交的整改任务，请及时处理");
                }
            }
        }
    }

    public void triggerManualReminder() {
        checkIncompleteRectifications();
    }
}
