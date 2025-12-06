package com.example.todoapp.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Task {
    private UUID id;
    private String title;
    private String description;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;
    private Priority priority;
    private Status status;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime completedAt;

    public Task() {
        // Jackson deserialization
    }

    public Task(String title, String description, LocalDate dueDate, Priority priority) {
        this.id = UUID.randomUUID();
        this.title = Objects.requireNonNull(title, "title cannot be null");
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority != null ? priority : Priority.MEDIUM;
        this.status = Status.PENDING;
    }

    // Getters and setters
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    @JsonIgnore
    public boolean isOverdue() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && status == Status.PENDING;
    }

    @JsonIgnore
    public String getFormattedTimeRemaining() {
        if (dueDate == null)
            return "";
        if (status == Status.COMPLETED)
            return " (Completed)";

        long days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dueDate);

        if (days < 0) {
            return " (Overdue by " + Math.abs(days) + " days)";
        } else if (days == 0) {
            return " (Due Today)";
        } else if (days == 1) {
            return " (Due Tomorrow)";
        } else {
            return " (" + days + " days left)";
        }
    }

    @Override
    public String toString() {
        return title + getFormattedTimeRemaining();
    }
}
