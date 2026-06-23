package com.example.view;

import com.example.controller.AuthController;
import com.example.util.LayoutHelper;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/*
1️⃣ MODERN AUTH CARD UI
2️⃣ LOGIN ONLY (SIGNUP REMOVED)
3️⃣ MVC COMPLIANT
*/

public class AuthView {

    private AuthController authController;
    private VBox card = new VBox(25);
    private Label titleLabel = new Label("Real Madrid Manager");

    public AuthView(Stage stage) {
        this.authController = new AuthController(stage);
    }

    public StackPane getView() {
        // --- LOGO ---
        ImageView logo = new ImageView();
        try {
            logo.setImage(new Image(getClass().getResourceAsStream("/images/logo.png")));
            logo.setFitWidth(100);
            logo.setPreserveRatio(true);
        } catch (Exception e) {
            // Logo not found yet, will be added by user
        }

        titleLabel.getStyleClass().add("title");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(360);
        titleLabel.setAlignment(Pos.CENTER);

        card.getStyleClass().add("auth-card");
        card.setAlignment(Pos.CENTER);
        
        showLoginForm(logo);

        return LayoutHelper.center(card);
    }

    private void showLoginForm(ImageView logo) {
        card.getChildren().clear();

        Label stepTitle = new Label("Secure Portal Login");
        stepTitle.getStyleClass().add("step-title");

        VBox fields = new VBox(15);
        fields.setAlignment(Pos.CENTER);

        TextField username = new TextField();
        username.setPromptText("Username");
        username.setPrefWidth(300);

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setPrefWidth(300);

        Button loginBtn = new Button("Login to Dashboard");
        loginBtn.getStyleClass().add("primary-button");
        loginBtn.setPrefWidth(300);
        loginBtn.setOnAction(e -> authController.handleLogin(username.getText(), password.getText()));

        fields.getChildren().addAll(username, password, loginBtn);

        if (logo.getImage() != null) card.getChildren().add(logo);
        card.getChildren().addAll(titleLabel, stepTitle, fields);
    }
}