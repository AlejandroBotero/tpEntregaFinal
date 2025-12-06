package com.example.todoapp.data;

import com.example.todoapp.domain.TaskRepository;
import com.example.todoapp.model.Priority;
import com.example.todoapp.model.Status;
import com.example.todoapp.model.Task;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SqliteTaskRepository implements TaskRepository {

    public SqliteTaskRepository() {
        Database.init();
    }

    @Override
    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks";
        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            List<Task> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void save(Task task) {
        String sql = "INSERT INTO tasks (id, title, description, due_date, priority, status, completed_at) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getId().toString());
            stmt.setString(2, task.getTitle());
            stmt.setString(3, task.getDescription());
            stmt.setString(4, task.getDueDate() != null ? task.getDueDate().toString() : null);
            stmt.setString(5, task.getPriority().name());
            stmt.setString(6, task.getStatus().name());
            stmt.setString(7, task.getCompletedAt() != null ? task.getCompletedAt().toString() : null);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, due_date = ?, priority = ?, status = ?, completed_at = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setString(3, task.getDueDate() != null ? task.getDueDate().toString() : null);
            stmt.setString(4, task.getPriority().name());
            stmt.setString(5, task.getStatus().name());
            stmt.setString(6, task.getCompletedAt() != null ? task.getCompletedAt().toString() : null);
            stmt.setString(7, task.getId().toString());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(UUID id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id.toString());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Task> search(String query) {
        String sql = "SELECT * FROM tasks WHERE LOWER(title) LIKE ? OR LOWER(description) LIKE ?";
        String pattern = "%" + query.toLowerCase() + "%";
        try (Connection conn = Database.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            ResultSet rs = stmt.executeQuery();
            List<Task> list = new ArrayList<>();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Task mapRow(ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        String title = rs.getString("title");
        String description = rs.getString("description");
        String dueStr = rs.getString("due_date");
        LocalDate due = dueStr != null ? LocalDate.parse(dueStr) : null;
        Priority priority = Priority.valueOf(rs.getString("priority"));
        Status status = Status.valueOf(rs.getString("status"));
        String completedStr = rs.getString("completed_at");
        LocalDateTime completedAt = completedStr != null ? LocalDateTime.parse(completedStr) : null;
        Task task = new Task(title, description, due, priority);
        task.setId(id);
        task.setStatus(status);
        task.setCompletedAt(completedAt);
        return task;
    }
}
