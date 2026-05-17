package com.quality.storage;

import com.quality.entity.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataStorage {
    public static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();
    public static final Map<String, QualityTask> QUALITY_TASKS = new ConcurrentHashMap<>();
    public static final Map<String, RectificationTask> RECTIFICATION_TASKS = new ConcurrentHashMap<>();
    public static final Map<String, QualityRule> QUALITY_RULES = new ConcurrentHashMap<>();
    public static final Map<String, Statistics> STATISTICS = new ConcurrentHashMap<>();
    public static final Map<String, Notification> NOTIFICATIONS = new ConcurrentHashMap<>();
    public static final Map<String, Integer> LOW_SCORE_COUNTS = new ConcurrentHashMap<>();
}
