package com.taskmanager;

import com.taskmanager.service.TaskManager;
import com.taskmanager.ui.TaskManagerView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        TaskManager manager = new TaskManager();
        TaskManagerView view = new TaskManagerView(manager);

        Scene scene = new Scene(view.getRoot(), 1000, 600);

        // SJSU colors: blue #0055A2, gold #E5A823
        view.getRoot().setStyle("-fx-base: #0055A2; -fx-background: #F2F5F9; -fx-control-inner-background: #FFFFFF; -fx-accent: #E5A823; -fx-focus-color: #E5A823;");

        stage.setTitle("Task Management System");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(450);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
