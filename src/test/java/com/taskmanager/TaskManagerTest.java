package com.taskmanager;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;
import com.taskmanager.service.TaskManager;

public class TaskManagerTest {

    @Test
    void addTaskShouldStoreTask() {
        TaskManager manager = new TaskManager();

        Task task = manager.addTask(
                "Finish assignment",
                "Complete the backend",
                Priority.HIGH,
                LocalDate.of(2026, 12, 2)
        );

        assertEquals(1, manager.getAllTasks().size());
        assertEquals("Finish assignment", task.getTitle());
        assertEquals(Priority.HIGH, task.getPriority());
    }

    @Test
    void updateTaskShouldChangeTaskInformation() {
        TaskManager manager = new TaskManager();

        Task task = manager.addTask(
                "Old title",
                "Old description",
                Priority.LOW,
                LocalDate.of(2026, 12, 1)
        );

        manager.updateTask(
                task.getId(),
                "New title",
                "New description",
                Priority.MEDIUM,
                LocalDate.of(2026, 12, 5)
        );

        assertEquals("New title", task.getTitle());
        assertEquals("New description", task.getDescription());
        assertEquals(Priority.MEDIUM, task.getPriority());
        assertEquals(LocalDate.of(2026, 12, 5), task.getDueDate());
    }

    @Test
    void completeAndDeleteTaskShouldWork() {
        TaskManager manager = new TaskManager();

        Task task = manager.addTask(
                "Test task",
                "Testing completion and deletion",
                Priority.MEDIUM,
                LocalDate.now()
        );

        manager.completeTask(task.getId());
        assertTrue(task.isCompleted());

        manager.deleteTask(task.getId());
        assertTrue(manager.getAllTasks().isEmpty());
    }
}