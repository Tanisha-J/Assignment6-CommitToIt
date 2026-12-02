package com.taskmanager.model;

import java.time.LocalDate;
import java.util.UUID;

public class Task {

    private final UUID id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate dueDate;
    private boolean completed;

    public Task(String title, String description,
                Priority priority, LocalDate dueDate) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }

        if (description == null) {
            throw new IllegalArgumentException("Description cannot be null.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("Priority must be selected.");
        }

        if (dueDate == null) {
            throw new IllegalArgumentException("Due date must be selected.");
        }

        this.id = UUID.randomUUID();
        this.title = title.trim();
        this.description = description.trim();
        this.priority = priority;
        this.dueDate = dueDate;
        this.completed = false;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void update(String title, String description,
                       Priority priority, LocalDate dueDate) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }

        if (description == null) {
            throw new IllegalArgumentException("Description cannot be null.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("Priority must be selected.");
        }

        if (dueDate == null) {
            throw new IllegalArgumentException("Due date must be selected.");
        }

        this.title = title.trim();
        this.description = description.trim();
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override
    public String toString() {
        return title + " (" + priority + ")";
    }
}