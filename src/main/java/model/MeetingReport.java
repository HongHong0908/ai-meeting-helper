package com.example.aihelper.model;

import java.util.List;

public class MeetingReport {
    private List<String> summary;         // 핵심 요약 (3줄)
    private List<ActionItem> actionItems; // 추출된 할 일 목록

    public List<String> getSummary() {
        return summary;
    }

    public List<ActionItem> getActionItems() {
        return actionItems;
    }
}