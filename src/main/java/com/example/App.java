package com.example;

import com.example.view.WelcomeView;
import javafx.application.Application;
import javafx.stage.Stage;

/*
1️⃣ ENTRY POINT ONLY
2️⃣ NO UI LOGIC HERE
*/

public class App extends Application {

    @Override
    public void start(Stage stage) {
        // --- APP ICON ---
        try {
            stage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/images/logo.png")));
        } catch (Exception e) {
            // Icon not found yet
        }
        
        stage.setTitle("Real Madrid Manager");
        new WelcomeView(stage).show();
    }

    public static void main(String[] args) {
        launch();
    }
}