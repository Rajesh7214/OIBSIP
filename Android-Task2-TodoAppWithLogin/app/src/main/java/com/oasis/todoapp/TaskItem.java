package com.oasis.todoapp;

/**
 * Data model representing a single user-specific to-do task.
 */
public class TaskItem {

    private final long id;
    private final long userId;
    private final String title;
    private final String notes;
    private boolean completed;

    public TaskItem(long id, long userId, String title, String notes, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.notes = notes == null ? "" : notes;
        this.completed = completed;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getNotes() {
        return notes;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
