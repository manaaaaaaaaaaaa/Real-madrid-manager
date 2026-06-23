package com.example.controller;

import com.example.model.User;
import com.example.service.AuthService;
import com.example.view.dashboard.AdminDashboardView;
import com.example.view.dashboard.MemberDashboardView;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class AuthController {

    private AuthService authService = new AuthService();
    private Stage stage;

    public AuthController(Stage stage) {
        this.stage = stage;
    }

    public void handleLogin(String username, String password) {

        try {
            // login() will throw if anything is wrong
            String role = authService.login(username, password);

            // SUCCESS — navigate to dashboard
            Scene nextScene;
            if ("ADMIN".equals(role)) {
                AdminController adminController = new AdminController(this::handleLogout);
                AdminDashboardView admin = new AdminDashboardView(adminController);
                nextScene = new Scene(admin.getView(), 1100, 700);
            } else {
                User loggedUser = authService.findUser(username);
                MemberController memberController = new MemberController(loggedUser, this::handleLogout);
                MemberDashboardView member = new MemberDashboardView(memberController);
                nextScene = new Scene(member.getView(), 1100, 700);
            }

            String css = getClass().getResource("/styles/main.css").toExternalForm();
            nextScene.getStylesheets().add(css);
            stage.setScene(nextScene);
            stage.centerOnScreen();

        } catch (Exception e) {
            showError("Login Error", e.getMessage());
        }
    }

    public void handleLogout() {
        com.example.view.AuthView authView = new com.example.view.AuthView(stage);
        Scene scene = new Scene(authView.getView(), 800, 500);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        stage.setScene(scene);
        stage.centerOnScreen();
    }

    private void showError(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}