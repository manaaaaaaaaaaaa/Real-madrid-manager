package com.example.view.components;

import java.util.function.Consumer;

import javafx.scene.control.Button;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/*
1️⃣ ROLE-BASED SIDEBAR
2️⃣ DYNAMIC NAVIGATION VIA CALLBACKS
*/

public class Sidebar extends VBox {

    public Sidebar(String role, Consumer<String> onNavigate, Runnable onLogout) {
        this.getStyleClass().add("sidebar");
        this.setSpacing(15);
        this.setPadding(new javafx.geometry.Insets(20));

        // --- LOGO ---
        try {
            javafx.scene.image.ImageView logo = new javafx.scene.image.ImageView(
                new javafx.scene.image.Image(getClass().getResourceAsStream("/images/logo.png"))
            );
            logo.setFitWidth(60);
            logo.setPreserveRatio(true);
            this.getChildren().add(logo);
        } catch (Exception e) {
            // Logo not found
        }
        
        if ("ADMIN".equals(role)) {
            setupAdminLinks(onNavigate);
        } else {
            setupMemberLinks(onNavigate);
        }
        
        // --- SPACER ---
        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        this.getChildren().add(spacer);
        
        // --- BOTTOM ---
        if (!"ADMIN".equals(role)) {
            this.getChildren().add(createSidebarButton("Profile", onNavigate));
        }
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().addAll("sidebar-button", "sidebar-logout");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> {
            if (onLogout != null) onLogout.run();
        });

        this.getChildren().add(logoutBtn);
    }

    private void setupAdminLinks(Consumer<String> onNavigate) {
        this.getChildren().addAll(
            createSidebarButton("Dashboard", onNavigate),
            createSidebarButton("Members", onNavigate),
            createSidebarButton("Activities", onNavigate),
            createSidebarButton("Registrations", onNavigate),
            createSidebarButton("Statistics", onNavigate)
        );
    }

    private void setupMemberLinks(Consumer<String> onNavigate) {
        this.getChildren().addAll(
            createSidebarButton("Activities", onNavigate),
            createSidebarButton("Registrations", onNavigate)
        );
    }

    private Button createSidebarButton(String text, Consumer<String> onNavigate) {
        Button btn = new Button(text);
        btn.getStyleClass().add("sidebar-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> onNavigate.accept(text));
        return btn;
    }
}
