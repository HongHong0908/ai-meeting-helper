package com.example.aihelper.model;

public class ActionItem {
    private String assignee; // 담당자
    private String task;     // 업무 내용
    private String dueDate;  // 기한

    public String getAssignee() {
        return assignee;
    }

    public String getTask() {
        return task;
    }

    public String getDueDate() {
        return dueDate;
    }

    @Override
    public String toString() {
        return String.format("- [%s] %s (기한: %s)", assignee, task, dueDate);
    }
}