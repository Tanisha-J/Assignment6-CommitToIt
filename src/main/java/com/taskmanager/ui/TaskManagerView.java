package com.taskmanager.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

import com.taskmanager.model.Priority;
import com.taskmanager.model.Task;
import com.taskmanager.service.TaskManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The main JavaFX screen: a form on the left for entering task details,
 * and a table on the right listing all tasks managed by {@link TaskManager}.
 */
public class TaskManagerView {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private static final String FILTER_ALL = "All tasks";
    private static final String FILTER_ACTIVE = "Active";
    private static final String FILTER_COMPLETED = "Completed";
    private static final String FILTER_OVERDUE = "Overdue";

    private final TaskManager manager;

    // Table data: taskItems mirrors manager.getAllTasks(); the table shows a filtered + sorted view of it.
    private final ObservableList<Task> taskItems = FXCollections.observableArrayList();
    private final FilteredList<Task> filteredTasks = new FilteredList<>(taskItems);
    private final TableView<Task> table = new TableView<>();

    // Form controls
    private final TextField titleField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final ComboBox<Priority> priorityBox = new ComboBox<>();
    private final DatePicker dueDatePicker = new DatePicker();

    // Action controls
    private final ComboBox<String> filterBox = new ComboBox<>();
    private final Button addButton = new Button("Add Task");
    private final Button updateButton = new Button("Update Task");
    private final Button clearFormButton = new Button("Clear Form");
    private final Button toggleCompleteButton = new Button("Mark Complete");
    private final Button deleteButton = new Button("Delete");
    private final Button clearAllButton = new Button("Clear All");
    private final Label statusLabel = new Label();

    private final BorderPane root = new BorderPane();

    public TaskManagerView(TaskManager manager) {
        this.manager = manager;

        root.setLeft(buildForm());
        root.setCenter(buildTaskList());
        root.setBottom(buildStatusBar());

        wireEvents();
        refreshTasks();
    }

    public Parent getRoot() {
        return root;
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private VBox buildForm() {
        Label header = new Label("Task Details");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        titleField.setPromptText("e.g. Finish assignment");

        descriptionArea.setPromptText("Optional details");
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(4);

        priorityBox.getItems().setAll(Priority.values());
        priorityBox.setValue(Priority.MEDIUM);
        priorityBox.setMaxWidth(Double.MAX_VALUE);

        dueDatePicker.setPromptText("Pick a date");
        dueDatePicker.setMaxWidth(Double.MAX_VALUE);

        addButton.setDefaultButton(true);
        addButton.setMaxWidth(Double.MAX_VALUE);
        updateButton.setMaxWidth(Double.MAX_VALUE);
        clearFormButton.setMaxWidth(Double.MAX_VALUE);

        VBox form = new VBox(8,
                header,
                new Label("Title *"), titleField,
                new Label("Description"), descriptionArea,
                new Label("Priority *"), priorityBox,
                new Label("Due Date *"), dueDatePicker,
                spacer(8),
                addButton, updateButton, clearFormButton);
        form.setPadding(new Insets(16));
        form.setPrefWidth(280);
        form.setStyle("-fx-background-color: -fx-control-inner-background-alt;"
                + " -fx-border-color: transparent derive(-fx-base, -15%) transparent transparent;");
        return form;
    }

    private VBox buildTaskList() {
        Label header = new Label("Tasks");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        filterBox.getItems().setAll(FILTER_ALL, FILTER_ACTIVE, FILTER_COMPLETED, FILTER_OVERDUE);
        filterBox.setValue(FILTER_ALL);

        HBox topBar = new HBox(8, header, growingSpacer(), new Label("Show:"), filterBox);
        topBar.setAlignment(Pos.CENTER_LEFT);

        configureTable();
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

        HBox actions = new HBox(8, toggleCompleteButton, deleteButton, growingSpacer(), clearAllButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(10, topBar, table, actions);
        box.setPadding(new Insets(16));
        return box;
    }

    private HBox buildStatusBar() {
        HBox bar = new HBox(statusLabel);
        bar.setPadding(new Insets(6, 16, 6, 16));
        bar.setStyle("-fx-border-color: derive(-fx-base, -15%) transparent transparent transparent;");
        return bar;
    }

    private void configureTable() {
        TableColumn<Task, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(statusOf(c.getValue())));
        statusCol.setPrefWidth(80);

        TableColumn<Task, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTitle()));
        titleCol.setPrefWidth(180);

        TableColumn<Task, Priority> priorityCol = new TableColumn<>("Priority");
        priorityCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPriority()));
        priorityCol.setPrefWidth(80);

        TableColumn<Task, LocalDate> dueCol = new TableColumn<>("Due Date");
        dueCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getDueDate()));
        dueCol.setCellFactory(col -> new TableCell<Task, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : DATE_FORMAT.format(date));
            }
        });
        dueCol.setPrefWidth(110);

        TableColumn<Task, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDescription()));
        descCol.setPrefWidth(220);

        table.getColumns().add(statusCol);
        table.getColumns().add(titleCol);
        table.getColumns().add(priorityCol);
        table.getColumns().add(dueCol);
        table.getColumns().add(descCol);
        table.setPlaceholder(new Label("No tasks to show. Add one using the form on the left."));

        // Grey out completed tasks, highlight overdue ones in red.
        table.setRowFactory(tv -> new TableRow<Task>() {
            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setStyle("");
                } else if (task.isCompleted()) {
                    setStyle("-fx-text-background-color: gray;");
                } else if (isOverdue(task)) {
                    setStyle("-fx-text-background-color: #c0392b;");
                } else {
                    setStyle("");
                }
            }
        });

        // Sorting: clicking column headers sorts; default is by due date.
        SortedList<Task> sortedTasks = new SortedList<>(filteredTasks);
        sortedTasks.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedTasks);
        table.getSortOrder().add(dueCol);
    }

    // ------------------------------------------------------------------
    // Event handling
    // ------------------------------------------------------------------

    private void wireEvents() {
        addButton.setOnAction(e -> addTask());
        updateButton.setOnAction(e -> updateSelectedTask());
        clearFormButton.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            clearForm();
        });
        toggleCompleteButton.setOnAction(e -> toggleSelectedTaskCompleted());
        deleteButton.setOnAction(e -> deleteSelectedTask());
        clearAllButton.setOnAction(e -> clearAllTasks());
        filterBox.setOnAction(e -> applyFilter());

        // Buttons that act on a selected task are disabled when nothing is selected.
        updateButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        toggleCompleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        // Selecting a task loads it into the form for editing.
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldTask, newTask) -> {
            if (newTask != null) {
                fillForm(newTask);
            }
            updateToggleButtonText();
        });
    }

    private void addTask() {
        try {
            Task task = manager.addTask(
                    titleField.getText(),
                    descriptionArea.getText(),
                    priorityBox.getValue(),
                    readDueDate());
            clearForm();
            refreshTasks();
            table.getSelectionModel().select(task);
        } catch (IllegalArgumentException ex) {
            showError("Could not add task", ex.getMessage());
        }
    }

    private void updateSelectedTask() {
        Task selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        try {
            manager.updateTask(
                    selected.getId(),
                    titleField.getText(),
                    descriptionArea.getText(),
                    priorityBox.getValue(),
                    readDueDate());
            refreshTasks();
        } catch (IllegalArgumentException ex) {
            showError("Could not update task", ex.getMessage());
        }
    }

    private void toggleSelectedTaskCompleted() {
        Task selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (selected.isCompleted()) {
            manager.markIncomplete(selected.getId());
        } else {
            manager.completeTask(selected.getId());
        }
        refreshTasks();
    }

    private void deleteSelectedTask() {
        Task selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (confirm("Delete task", "Delete \"" + selected.getTitle() + "\"?")) {
            manager.deleteTask(selected.getId());
            clearForm();
            refreshTasks();
        }
    }

    private void clearAllTasks() {
        if (manager.getAllTasks().isEmpty()) {
            return;
        }
        if (confirm("Clear all tasks", "Delete all " + manager.getAllTasks().size() + " tasks? This cannot be undone.")) {
            manager.clearAllTasks();
            clearForm();
            refreshTasks();
        }
    }

    private void applyFilter() {
        String filter = filterBox.getValue();
        if (FILTER_ACTIVE.equals(filter)) {
            filteredTasks.setPredicate(task -> !task.isCompleted());
        } else if (FILTER_COMPLETED.equals(filter)) {
            filteredTasks.setPredicate(Task::isCompleted);
        } else if (FILTER_OVERDUE.equals(filter)) {
            filteredTasks.setPredicate(TaskManagerView::isOverdue);
        } else {
            filteredTasks.setPredicate(task -> true);
        }
        updateStatus();
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Reloads the table from the TaskManager, keeping the current selection if possible. */
    private void refreshTasks() {
        Task selected = table.getSelectionModel().getSelectedItem();
        taskItems.setAll(manager.getAllTasks());
        table.refresh(); // tasks are edited in place, so force the cells to redraw
        if (selected != null && table.getItems().contains(selected)) {
            table.getSelectionModel().select(selected);
        }
        updateToggleButtonText();
        updateStatus();
    }

    private void fillForm(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription());
        priorityBox.setValue(task.getPriority());
        dueDatePicker.setValue(task.getDueDate());
    }

    private void clearForm() {
        titleField.clear();
        descriptionArea.clear();
        priorityBox.setValue(Priority.MEDIUM);
        dueDatePicker.setValue(null);
        dueDatePicker.getEditor().clear();
        titleField.requestFocus();
    }

    /**
     * Reads the due date from the picker's text field. A date typed by hand is not
     * committed to {@code getValue()} until Enter is pressed, so parse the text directly.
     */
    private LocalDate readDueDate() {
        String text = dueDatePicker.getEditor().getText();
        if (text == null || text.trim().isEmpty()) {
            return null; // Task will reject this with a clear message
        }
        try {
            return dueDatePicker.getConverter().fromString(text.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Due date \"" + text.trim() + "\" is not a valid date.");
        }
    }

    private void updateToggleButtonText() {
        Task selected = table.getSelectionModel().getSelectedItem();
        toggleCompleteButton.setText(selected != null && selected.isCompleted()
                ? "Mark Incomplete" : "Mark Complete");
    }

    private void updateStatus() {
        int total = taskItems.size();
        long completed = taskItems.stream().filter(Task::isCompleted).count();
        long overdue = taskItems.stream().filter(TaskManagerView::isOverdue).count();
        statusLabel.setText(String.format("Showing %d of %d tasks   |   %d completed   |   %d overdue",
                filteredTasks.size(), total, completed, overdue));
    }

    private static boolean isOverdue(Task task) {
        return !task.isCompleted() && task.getDueDate().isBefore(LocalDate.now());
    }

    private static String statusOf(Task task) {
        if (task.isCompleted()) {
            return "Done";
        }
        return isOverdue(task) ? "Overdue" : "Open";
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.initOwner(root.getScene().getWindow());
        alert.showAndWait();
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.initOwner(root.getScene().getWindow());
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static Region spacer(double height) {
        Region r = new Region();
        r.setMinHeight(height);
        return r;
    }

    private static Region growingSpacer() {
        Region r = new Region();
        HBox.setHgrow(r, javafx.scene.layout.Priority.ALWAYS);
        return r;
    }
}
