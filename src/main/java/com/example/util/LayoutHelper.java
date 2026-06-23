package com.example.util;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/*
1️⃣ GLOBAL LAYOUT WRAPPER SYSTEM
2️⃣ AUTO SCROLL SUPPORT FOR ALL SCREENS
*/

public class LayoutHelper {

    // Wraps a VBox into a centered screen
    public static StackPane center(VBox content) {
        // 1️⃣ create root container
        StackPane root = new StackPane();

        // 2️⃣ force center alignment
        root.setAlignment(Pos.CENTER);

        // 3️⃣ return centered UI
        root.getChildren().add(content);

        return root;
    }

    // Wraps any Node into a scrollable StackPane
    public static StackPane wrapScrollable(Node content) {
        // 1️⃣ create scroll pane
        ScrollPane scroll = new ScrollPane(content);
        
        // 2️⃣ settings for modern feel
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        
        // 3️⃣ remove default border/background from scrollpane
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-border-color: transparent;");

        // 4️⃣ wrap into a StackPane root
        StackPane root = new StackPane(scroll);
        root.setStyle("-fx-background-color: white;");
        
        return root;
    }
}
