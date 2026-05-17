package com.quality.controller;

import com.quality.entity.*;
import com.quality.service.QualityService;
import com.quality.service.ScheduledTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class QualityController {

    @Autowired
    private QualityService qualityService;

    @Autowired
    private ScheduledTaskService scheduledTaskService;

    @PostConstruct
    public void init() {
        qualityService.initDefaultData();
    }

    @PostMapping("/session")
    public Session createSession(@RequestBody Session session) {
        return qualityService.createSession(session);
    }

    @GetMapping("/tasks/pending")
    public List<QualityTask> getPendingTasks() {
        return qualityService.getPendingTasks();
    }

    @GetMapping("/tasks")
    public List<QualityTask> getAllTasks() {
        return qualityService.getAllTasks();
    }

    @PostMapping("/tasks/{taskId}/claim")
    public QualityTask claimTask(@PathVariable String taskId, @RequestBody Map<String, String> body) {
        return qualityService.claimTask(taskId, body.get("inspectorId"), body.get("inspectorName"));
    }

    @PostMapping("/tasks/{taskId}/complete")
    public QualityTask completeTask(@PathVariable String taskId, @RequestBody Map<String, Object> body) {
        return qualityService.completeTask(taskId, (Integer) body.get("score"), (String) body.get("feedback"));
    }

    @GetMapping("/rectifications")
    public List<RectificationTask> getAllRectifications() {
        return qualityService.getAllRectifications();
    }

    @PostMapping("/rectifications/{taskId}/submit")
    public RectificationTask submitExplanation(@PathVariable String taskId, @RequestBody Map<String, String> body) {
        return qualityService.submitExplanation(taskId, body.get("explanation"));
    }

    @PostMapping("/rectifications/{taskId}/review")
    public RectificationTask reviewTask(@PathVariable String taskId, @RequestBody Map<String, Object> body) {
        return qualityService.reviewTask(taskId, (Boolean) body.get("passed"), 
                (String) body.get("reviewerId"), (String) body.get("reviewerName"));
    }

    @GetMapping("/statistics")
    public List<Statistics> getAllStatistics() {
        return qualityService.getAllStatistics();
    }

    @GetMapping("/rules")
    public List<QualityRule> getAllRules() {
        return qualityService.getAllRules();
    }

    @PostMapping("/rules")
    public QualityRule saveRule(@RequestBody QualityRule rule) {
        return qualityService.saveRule(rule);
    }

    @GetMapping("/notifications/{userId}")
    public List<Notification> getNotifications(@PathVariable String userId) {
        return qualityService.getNotifications(userId);
    }

    @GetMapping("/notifications")
    public List<Notification> getAllNotifications() {
        return qualityService.getAllNotifications();
    }

    @PostMapping("/notifications/trigger")
    public String triggerReminder() {
        scheduledTaskService.triggerManualReminder();
        return "提醒已触发";
    }
}
