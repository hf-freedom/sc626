package com.quality.service;

import com.quality.entity.*;
import com.quality.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class QualityService {

    public Session createSession(Session session) {
        session.setId(UUID.randomUUID().toString());
        session.setEndTime(LocalDateTime.now());
        DataStorage.SESSIONS.put(session.getId(), session);
        createQualityTask(session);
        return session;
    }

    public QualityTask createQualityTask(Session session) {
        QualityTask task = new QualityTask();
        task.setId(UUID.randomUUID().toString());
        task.setSessionId(session.getId());
        task.setSession(session);
        task.setStatus("PENDING");
        task.setCreateTime(LocalDateTime.now());
        task.setPriority(calculatePriority(session));
        DataStorage.QUALITY_TASKS.put(task.getId(), task);
        return task;
    }

    public Integer calculatePriority(Session session) {
        int priority = 0;
        QualityRule rule = getActiveRule();
        if (rule != null) {
            if (session.getHasComplaint()) {
                priority += 50;
            }
            if (session.getComplaintKeywords() != null && !session.getComplaintKeywords().isEmpty()) {
                for (String keyword : rule.getComplaintKeywords()) {
                    if (session.getComplaintKeywords().contains(keyword)) {
                        priority += 30;
                        break;
                    }
                }
            }
            if (session.getDuration() > rule.getDurationThreshold()) {
                priority += 20;
            }
        }
        return priority;
    }

    public List<QualityTask> getPendingTasks() {
        return DataStorage.QUALITY_TASKS.values().stream()
                .filter(t -> "PENDING".equals(t.getStatus()))
                .sorted((a, b) -> b.getPriority() - a.getPriority())
                .collect(Collectors.toList());
    }

    public QualityTask claimTask(String taskId, String inspectorId, String inspectorName) {
        QualityTask task = DataStorage.QUALITY_TASKS.get(taskId);
        if (task != null && "PENDING".equals(task.getStatus())) {
            task.setStatus("PROCESSING");
            task.setInspectorId(inspectorId);
            task.setInspectorName(inspectorName);
            task.setClaimTime(LocalDateTime.now());
        }
        return task;
    }

    public QualityTask completeTask(String taskId, Integer score, String feedback) {
        QualityTask task = DataStorage.QUALITY_TASKS.get(taskId);
        if (task != null && "PROCESSING".equals(task.getStatus())) {
            task.setStatus("COMPLETED");
            task.setScore(score);
            task.setFeedback(feedback);
            task.setCompleteTime(LocalDateTime.now());
            updateStatistics(task);
            QualityRule rule = getActiveRule();
            if (rule != null && score < rule.getScoreThreshold()) {
                createRectificationTask(task);
            }
            checkTrainingSuggestion(task.getSession().getCustomerServiceId());
        }
        return task;
    }

    public RectificationTask createRectificationTask(QualityTask qualityTask) {
        RectificationTask task = new RectificationTask();
        task.setId(UUID.randomUUID().toString());
        task.setQualityTaskId(qualityTask.getId());
        task.setSessionId(qualityTask.getSessionId());
        task.setCustomerServiceId(qualityTask.getSession().getCustomerServiceId());
        task.setCustomerServiceName(qualityTask.getSession().getCustomerServiceName());
        task.setStatus("PENDING_SUBMIT");
        task.setCreateTime(LocalDateTime.now());
        DataStorage.RECTIFICATION_TASKS.put(task.getId(), task);
        createNotification(task.getCustomerServiceId(), task.getCustomerServiceName(), 
                "RECTIFICATION", "您有新的整改任务需要处理");
        return task;
    }

    public RectificationTask submitExplanation(String taskId, String explanation) {
        RectificationTask task = DataStorage.RECTIFICATION_TASKS.get(taskId);
        if (task != null && "PENDING_SUBMIT".equals(task.getStatus())) {
            task.setStatus("PENDING_REVIEW");
            task.setExplanation(explanation);
            task.setSubmitTime(LocalDateTime.now());
            createNotification("admin", "主管", "REVIEW", "有新的整改任务待复核");
        }
        return task;
    }

    public RectificationTask reviewTask(String taskId, Boolean passed, String reviewerId, String reviewerName) {
        RectificationTask task = DataStorage.RECTIFICATION_TASKS.get(taskId);
        if (task != null && "PENDING_REVIEW".equals(task.getStatus())) {
            task.setReviewerId(reviewerId);
            task.setReviewerName(reviewerName);
            task.setReviewTime(LocalDateTime.now());
            if (passed) {
                task.setStatus("COMPLETED");
                task.setReviewResult("PASSED");
                updateRectificationStatistics(task.getCustomerServiceId(), true);
            } else {
                task.setStatus("PENDING_SUBMIT");
                task.setReviewResult("REJECTED");
                createNotification(task.getCustomerServiceId(), task.getCustomerServiceName(),
                        "RECTIFICATION", "您的整改任务复核不通过，请重新提交");
            }
        }
        return task;
    }

    public void checkTrainingSuggestion(String csId) {
        int count = DataStorage.LOW_SCORE_COUNTS.getOrDefault(csId, 0);
        QualityRule rule = getActiveRule();
        if (rule != null && count >= rule.getLowScoreThreshold()) {
            Statistics stats = DataStorage.STATISTICS.get(csId);
            if (stats != null) {
                stats.setTrainingSuggestion("建议参加服务质量提升培训");
            }
        }
    }

    public void updateStatistics(QualityTask task) {
        String csId = task.getSession().getCustomerServiceId();
        Statistics stats = DataStorage.STATISTICS.computeIfAbsent(csId, k -> {
            Statistics s = new Statistics();
            s.setCustomerServiceId(csId);
            s.setCustomerServiceName(task.getSession().getCustomerServiceName());
            s.setTotalTasks(0);
            s.setLowScoreCount(0);
            s.setRectificationCount(0);
            s.setCompletedRectificationCount(0);
            s.setComplaintCount(0);
            return s;
        });
        stats.setTotalTasks(stats.getTotalTasks() + 1);
        QualityRule rule = getActiveRule();
        if (rule != null && task.getScore() < rule.getScoreThreshold()) {
            stats.setLowScoreCount(stats.getLowScoreCount() + 1);
            DataStorage.LOW_SCORE_COUNTS.put(csId, stats.getLowScoreCount());
        }
        if (task.getSession().getHasComplaint()) {
            stats.setComplaintCount(stats.getComplaintCount() + 1);
        }
        stats.setLowScoreRate(stats.getTotalTasks() > 0 ? 
                (double) stats.getLowScoreCount() / stats.getTotalTasks() : 0);
        stats.setComplaintAssociationRate(stats.getTotalTasks() > 0 ?
                (double) stats.getComplaintCount() / stats.getTotalTasks() : 0);
    }

    public void updateRectificationStatistics(String csId, boolean completed) {
        Statistics stats = DataStorage.STATISTICS.get(csId);
        if (stats != null) {
            stats.setRectificationCount(stats.getRectificationCount() + 1);
            if (completed) {
                stats.setCompletedRectificationCount(stats.getCompletedRectificationCount() + 1);
            }
            stats.setRectificationCompletionRate(stats.getRectificationCount() > 0 ?
                    (double) stats.getCompletedRectificationCount() / stats.getRectificationCount() : 0);
        }
    }

    public QualityRule getActiveRule() {
        return DataStorage.QUALITY_RULES.values().stream()
                .filter(QualityRule::getEnabled)
                .findFirst()
                .orElse(null);
    }

    public QualityRule saveRule(QualityRule rule) {
        rule.setId(UUID.randomUUID().toString());
        rule.setEnabled(true);
        DataStorage.QUALITY_RULES.values().forEach(r -> r.setEnabled(false));
        DataStorage.QUALITY_RULES.put(rule.getId(), rule);
        return rule;
    }

    public void createNotification(String userId, String userName, String type, String content) {
        Notification notification = new Notification();
        notification.setId(UUID.randomUUID().toString());
        notification.setUserId(userId);
        notification.setUserName(userName);
        notification.setType(type);
        notification.setContent(content);
        notification.setRead(false);
        notification.setCreateTime(LocalDateTime.now());
        DataStorage.NOTIFICATIONS.put(notification.getId(), notification);
    }

    public List<RectificationTask> getIncompleteRectifications() {
        return DataStorage.RECTIFICATION_TASKS.values().stream()
                .filter(t -> !"COMPLETED".equals(t.getStatus()))
                .collect(Collectors.toList());
    }

    public List<Statistics> getAllStatistics() {
        return new ArrayList<>(DataStorage.STATISTICS.values());
    }

    public List<QualityTask> getAllTasks() {
        return new ArrayList<>(DataStorage.QUALITY_TASKS.values());
    }

    public List<RectificationTask> getAllRectifications() {
        return new ArrayList<>(DataStorage.RECTIFICATION_TASKS.values());
    }

    public List<Notification> getNotifications(String userId) {
        return DataStorage.NOTIFICATIONS.values().stream()
                .filter(n -> userId.equals(n.getUserId()))
                .collect(Collectors.toList());
    }

    public List<Notification> getAllNotifications() {
        return DataStorage.NOTIFICATIONS.values().stream()
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .collect(Collectors.toList());
    }

    public void initDefaultData() {
        if (DataStorage.QUALITY_RULES.isEmpty()) {
            QualityRule rule = new QualityRule();
            rule.setId(UUID.randomUUID().toString());
            rule.setName("默认质检规则");
            rule.setScoreThreshold(60);
            rule.setComplaintKeywords(Arrays.asList("投诉", "不满", "太差", "不满意", "退款"));
            rule.setDurationThreshold(600);
            rule.setLowScoreThreshold(3);
            rule.setEnabled(true);
            DataStorage.QUALITY_RULES.put(rule.getId(), rule);
        }
    }
}
