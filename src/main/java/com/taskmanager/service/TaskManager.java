package com.taskmanager.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;

public class TaskManager {

    private final List<Task> tasks = new ArrayList<>();

    public Task addTask(String title, String description,
                        Priority priority, LocalDate dueDate) {

        Task task = new Task(title, description, priority, dueDate);
        tasks.add(task);
        return task;
    }

    public List<Task> getAllTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public Task findTask(UUID id) {
        for (Task task : tasks) {
            if (task.getId().equals(id)) {
                return task;
            }
        }

        throw new NoSuchElementException("Task not found.");
    }

    public void updateTask(UUID id, String title, String description,
                           Priority priority, LocalDate dueDate) {

        Task task = findTask(id);
        task.update(title, description, priority, dueDate);
    }

    public void deleteTask(UUID id) {
        Task task = findTask(id);
        tasks.remove(task);
    }

    public void completeTask(UUID id) {
        Task task = findTask(id);
        task.setCompleted(true);
    }

    public void markIncomplete(UUID id) {
        Task task = findTask(id);
        task.setCompleted(false);
    }

    public void clearAllTasks() {
        tasks.clear();
    }
}