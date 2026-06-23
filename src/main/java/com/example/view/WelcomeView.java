package com.example.view;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import com.example.util.LayoutHelper;

public class WelcomeView {

    private Stage stage;

    public WelcomeView(Stage stage) {
        this.stage = stage;
    }

    public void show() {

        // ================= TITLE =================
        Label title = new Label("Real Madrid Club Manager");
        title.getStyleClass().add("title");

        // ================= SUBTITLE =================
        Label subtitle = new Label("Manage players, staff and activities");
        subtitle.getStyleClass().add("subtitle");

        // ================= BUTTON =================
        Button startBtn = new Button("Get Started");
        startBtn.getStyleClass().add("primary-button");

        // ================= CARD =================
        VBox card = new VBox(15, title, subtitle, startBtn);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);

        // ================= ROOT =================
        StackPane root = LayoutHelper.center(card);

        Scene scene = new Scene(root, 800, 500);

        // IMPORTANT: attach CSS file
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

        // navigation (temporary)
        startBtn.setOnAction(e -> {
            root.getChildren().setAll(new com.example.view.AuthView(stage).getView());
        });

        stage.setTitle("Real Madrid Manager");
        stage.setScene(scene);
        stage.show();
    }
}