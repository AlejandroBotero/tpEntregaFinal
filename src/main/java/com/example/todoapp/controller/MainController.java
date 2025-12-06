package com.example.todoapp.controller;

import com.example.todoapp.data.SqliteTaskRepository;
import com.example.todoapp.model.Priority;
import com.example.todoapp.model.Status;
import com.example.todoapp.model.Task;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.Node;
import javafx.scene.input.KeyEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MainController {
    @FXML
    private ListView<Task> taskListView;
    @FXML
    private TextField searchField;
    @FXML
    private ChoiceBox<String> themeChoiceBox;

    private final SqliteTaskRepository taskRepository = new SqliteTaskRepository();
    private ObservableList<Task> masterTaskList;
    private ObservableList<Task> filteredTaskList;

    @FXML
    public void initialize() {
        // Load tasks from storage
        List<Task> tasks = taskRepository.findAll();
        masterTaskList = FXCollections.observableArrayList(tasks);
        filteredTaskList = FXCollections.observableArrayList(masterTaskList);
        taskListView.setItems(filteredTaskList);
        taskListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Task item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                }
            }
        });
        // Theme choice box default
        themeChoiceBox.setValue("Light");
        applyTheme("Light");
    }

    @FXML
    private void handleAddTask(ActionEvent event) {
        Optional<Task> result = showTaskDialog(null);
        result.ifPresent(task -> {
            taskRepository.save(task);
            masterTaskList.add(task);
            refreshFilteredList();
        });
    }

    @FXML
    private void handleEditTask(ActionEvent event) {
        Task selected = taskListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selección requerida", "Por favor, seleccione una tarea para editar.");
            return;
        }
        Optional<Task> result = showTaskDialog(selected);
        result.ifPresent(updated -> {
            // Update fields of selected task
            selected.setTitle(updated.getTitle());
            selected.setDescription(updated.getDescription());
            selected.setDueDate(updated.getDueDate());
            selected.setPriority(updated.getPriority());
            // status may be edited as well
            selected.setStatus(updated.getStatus());
            if (updated.getStatus() == Status.COMPLETED && selected.getCompletedAt() == null) {
                selected.setCompletedAt(java.time.LocalDateTime.now());
            }
            taskRepository.update(selected);
            refreshFilteredList();
        });
    }

    @FXML
    private void handleDeleteTask(ActionEvent event) {
        Task selected = taskListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selección requerida", "Por favor, seleccione una tarea para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText("¿Está seguro de eliminar la tarea \"" + selected.getTitle() + "\"?");
        Optional<ButtonType> choice = confirm.showAndWait();
        if (choice.isPresent() && choice.get() == ButtonType.OK) {
            taskRepository.delete(selected.getId());
            masterTaskList.remove(selected);
            refreshFilteredList();
        }
    }

    @FXML
    private void handleSearch(KeyEvent event) {
        refreshFilteredList();
    }

    @FXML
    private void handleThemeChange(ActionEvent event) {
        String theme = themeChoiceBox.getValue();
        applyTheme(theme);
    }

    private void refreshFilteredList() {
        String query = searchField.getText();
        if (query == null || query.isBlank()) {
            filteredTaskList.setAll(masterTaskList);
        } else {
            String lower = query.toLowerCase();
            List<Task> filtered = masterTaskList.stream()
                    .filter(t -> t.getTitle().toLowerCase().contains(lower) ||
                            (t.getDescription() != null && t.getDescription().toLowerCase().contains(lower)))
                    .collect(Collectors.toList());
            filteredTaskList.setAll(filtered);
        }
    }

    private Optional<Task> showTaskDialog(Task existing) {
        Dialog<Task> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Crear Tarea" : "Editar Tarea");
        dialog.initModality(Modality.APPLICATION_MODAL);
        // ---- UI ----
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        TextField titleField = new TextField();
        titleField.setPromptText("Título");
        TextArea descArea = new TextArea();
        descArea.setPromptText("Descripción (opcional)");
        DatePicker dueDatePicker = new DatePicker();
        ChoiceBox<Priority> priorityChoice = new ChoiceBox<>(FXCollections.observableArrayList(Priority.values()));
        priorityChoice.setValue(Priority.MEDIUM);
        ChoiceBox<Status> statusChoice = new ChoiceBox<>(FXCollections.observableArrayList(Status.values()));
        statusChoice.setValue(Status.PENDING);

        if (existing != null) {
            titleField.setText(existing.getTitle());
            descArea.setText(existing.getDescription());
            dueDatePicker.setValue(existing.getDueDate());
            priorityChoice.setValue(existing.getPriority());
            statusChoice.setValue(existing.getStatus());
        }

        grid.add(new Label("Título:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Descripción:"), 0, 1);
        grid.add(descArea, 1, 1);
        grid.add(new Label("Fecha límite:"), 0, 2);
        grid.add(dueDatePicker, 1, 2);
        grid.add(new Label("Prioridad:"), 0, 3);
        grid.add(priorityChoice, 1, 3);
        grid.add(new Label("Estado:"), 0, 4);
        grid.add(statusChoice, 1, 4);

        dialog.getDialogPane().setContent(grid);
        ButtonType okButtonType = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        // Validation: title required, due date not in past
        Node okButton = dialog.getDialogPane().lookupButton(okButtonType);
        okButton.setDisable(true);
        titleField.textProperty().addListener((obs, oldV, newV) -> {
            okButton.setDisable(newV.trim().isEmpty());
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                String title = titleField.getText().trim();
                String desc = descArea.getText().trim();
                LocalDate due = dueDatePicker.getValue();
                Priority prio = priorityChoice.getValue();
                Status stat = statusChoice.getValue();
                // Business rule: due date cannot be before today
                if (due != null && due.isBefore(LocalDate.now())) {
                    showAlert("Fecha inválida", "La fecha límite no puede ser anterior a hoy.");
                    return null;
                }
                if (existing == null) {
                    return new Task(title, desc.isEmpty() ? null : desc, due, prio);
                } else {
                    // Update existing task (keep id and completedAt)
                    existing.setTitle(title);
                    existing.setDescription(desc.isEmpty() ? null : desc);
                    existing.setDueDate(due);
                    existing.setPriority(prio);
                    existing.setStatus(stat);
                    if (stat == Status.COMPLETED && existing.getCompletedAt() == null) {
                        existing.setCompletedAt(java.time.LocalDateTime.now());
                    }
                    return existing;
                }
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void applyTheme(String theme) {
        if (taskListView.getScene() == null) {
            return;
        }
        // Load CSS from resources
        String cssFile = theme.equalsIgnoreCase("Dark") ? "/com/example/todoapp/dark.css"
                : "/com/example/todoapp/light.css";
        // Clear existing stylesheets
        Stage stage = (Stage) taskListView.getScene().getWindow();
        if (stage != null && stage.getScene() != null) {
            stage.getScene().getStylesheets().clear();
            stage.getScene().getStylesheets().add(getClass().getResource(cssFile).toExternalForm());
        }
    }
}
