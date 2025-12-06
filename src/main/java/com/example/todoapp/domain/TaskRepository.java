package com.example.todoapp.domain;

import com.example.todoapp.model.Task;
import java.util.List;
import java.util.UUID;

public interface TaskRepository {
    List<Task> findAll();

    void save(Task task);

    void update(Task task);

    void delete(UUID id);

    List<Task> search(String query);
}
