package com.example.view.dashboard;

import com.example.controller.MemberController;
import com.example.model.Activity;
import com.example.model.Registration;
import com.example.view.components.Sidebar;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/*
1️⃣ MEMBER DASHBOARD
2️⃣ DYNAMIC SECTION SWITCHING
3️⃣ HANDLES REGISTRATIONS & PASSWORD CHANGE
*/

public class MemberDashboardView {

    private MemberController controller;
    private BorderPane root = new BorderPane();
    private VBox contentArea = new VBox(25);
    private boolean mustChangePassword = false;

    public MemberDashboardView(MemberController controller) {
        this.controller = controller;
        contentArea.setStyle("-fx-padding: 40;");
    }

    public BorderPane getView() {
        root.setLeft(new Sidebar("MEMBER", this::switchSection, controller::handleLogout));

        mustChangePassword = controller.getCurrentUser().isFirstLogin();

        if (mustChangePassword) {
            showFirstLoginPrompt();
        } else {
            switchSection("Activities");
        }

        // Wrap contentArea in ScrollPane so it scrolls when content is too long
        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");

        root.setCenter(scrollPane);
        return root;
    }

    private void showFirstLoginPrompt() {
        contentArea.getChildren().clear();

        Label title = new Label("Welcome! Please change your password ");
        title.getStyleClass().add("title");
        // NEW PASSWORD FIELDS

        PasswordField newPass = new PasswordField();
        newPass.setPromptText("New Password (min 6 chars, 1 number)");
        newPass.setMaxWidth(300);

        PasswordField confirmPass = new PasswordField();
        confirmPass.setPromptText("Confirm New Password");
        confirmPass.setMaxWidth(300);

        // Password rules hint
        Label rules = new Label("Password rules: min 6 characters, at least 1 number.");
        rules.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 11px;");
        rules.setMaxWidth(300);
        rules.setWrapText(true);

        Button save = new Button("Update Password");
        save.getStyleClass().addAll("modern-button", "btn-primary");
        // VALIDATION FOR NEW PASS & SAVE LOGIC
        save.setOnAction(e -> {
            try {
                String password = newPass.getText();

                // VALIDATION — empty
                if (password.trim().isEmpty()) {
                    throw new Exception("Password cannot be empty.");
                }

                // VALIDATION — minimum 6 characters
                if (password.length() < 6) {
                    throw new Exception("Password must be at least 6 characters.");
                }

                // VALIDATION — at least 1 number
                boolean hasNumber = false;
                for (char c : password.toCharArray()) {
                    if (Character.isDigit(c)) {
                        hasNumber = true;
                        break;
                    }
                }
                if (!hasNumber) {
                    throw new Exception("Password must contain at least 1 number.");
                }

                // VALIDATION — confirm password
                if (!password.equals(confirmPass.getText())) {
                    throw new Exception("Passwords do not match.");
                }

                controller.changePassword(password);
                mustChangePassword = false;
                showSuccess("Password updated successfully! Welcome to the club!");
                switchSection("Activities");

            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Validation Error");
                alert.setHeaderText(null);
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        });

        contentArea.getChildren().addAll(
                title,
                new Label("Since this is your first login, you must set a new password."),
                newPass,
                confirmPass,
                rules,
                save);
    }

    private void switchSection(String section) {
        if (mustChangePassword) {
            return; // BLOCK EVERYTHING
        }

        contentArea.getChildren().clear();

        if ("Activities".equals(section)) {
            showActivities();
        } else if ("Profile".equals(section)) {
            showProfile();
        } else if ("Registrations".equals(section)) {
            showMyRegistrations();
        }
    }

    private void showActivities() {
        Label title = new Label("Available Activities ⚽");
        title.getStyleClass().add("title");
        contentArea.getChildren().add(title);

        FlowPane grid = new FlowPane(25, 25);
        for (Activity act : controller.getAvailableActivities()) {
            VBox card = new VBox(15);
            card.getStyleClass().add("card");
            card.setPrefWidth(320);

            Label name = new Label("⚽ " + act.getName());
            name.getStyleClass().add("step-title");

            Label desc = new Label(act.getDescription());
            desc.setWrapText(true);
            desc.setStyle("-fx-font-size: 14px; -fx-text-fill: #4B5563; -fx-min-height: 40;");

            int remaining = controller.getRemainingSpots(act);
            Label spots = new Label("Remaining Spots: " + remaining + "/" + act.getCapacity());

            Label statusBadge;
            if (remaining == 0) {
                statusBadge = new Label("🔴 FULL");
                statusBadge.setStyle(
                        "-fx-background-color: #FEE2E2; -fx-text-fill: #EF4444; " +
                                "-fx-padding: 4 10; -fx-background-radius: 20; " +
                                "-fx-font-weight: bold; -fx-font-size: 11px;");
            } else if (remaining <= 3) {
                statusBadge = new Label("⚠️ " + remaining + " spots left");
                statusBadge.setStyle(
                        "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E; " +
                                "-fx-padding: 4 10; -fx-background-radius: 20; " +
                                "-fx-font-weight: bold; -fx-font-size: 11px;");
            } else {
                statusBadge = new Label("🟢 OPEN");
                statusBadge.setStyle(
                        "-fx-background-color: #D1FAE5; -fx-text-fill: #10B981; " +
                                "-fx-padding: 4 10; -fx-background-radius: 20; " +
                                "-fx-font-weight: bold; -fx-font-size: 11px;");
            }

            HBox statusRow = new HBox(10, statusBadge, spots);
            statusRow.setAlignment(Pos.CENTER_LEFT);

            Label scheduleLabel = new Label(act.getSchedule());
            scheduleLabel.setWrapText(true);
            scheduleLabel.setMaxWidth(260);

            HBox scheduleBox = new HBox(10, new Label("🕒"), scheduleLabel);
            scheduleBox.setStyle("-fx-text-fill: #6B7280;");

            boolean alreadyRegistered = controller.isUserRegistered(act.getId());

            Button regBtn = new Button(alreadyRegistered ? "Already Registered" : "Register Now");
            regBtn.getStyleClass().addAll("modern-button", "btn-primary");
            regBtn.setMaxWidth(Double.MAX_VALUE);
            regBtn.setDisable(remaining <= 0 || alreadyRegistered);

            regBtn.setOnAction(e -> {
                regBtn.setDisable(true);
                try {
                    controller.registerForActivity(act.getId());
                    showSuccess("Registration submitted successfully! Waiting for approval.");
                    switchSection("Registrations");
                } catch (Exception ex) {
                    showError("Error", ex.getMessage());
                    regBtn.setDisable(false);
                }
            });

            card.getChildren().addAll(name, desc, scheduleBox, statusRow);

            if (alreadyRegistered) {
                Label badge = new Label("✔ Already Registered");
                badge.setStyle(
                        "-fx-background-color: #E0E7FF;" +
                                "-fx-text-fill: #3730A3;" +
                                "-fx-padding: 4 10;" +
                                "-fx-background-radius: 20;");
                card.getChildren().add(badge);
            }

            card.getChildren().add(regBtn);
            grid.getChildren().add(card);
        }
        contentArea.getChildren().add(grid);
    }

    private void showMyRegistrations() {
        Label title = new Label("My Registrations 📋");
        title.getStyleClass().add("title");
        contentArea.getChildren().add(title);

        // --- NOTIFICATIONS ---
        VBox notifBox = new VBox(8);
        boolean hasNotif = false;

        for (Registration reg : controller.getUserRegistrations()) {
            // Find activity name
            String actName = "Unknown Activity";
            for (Activity act : controller.getAvailableActivities()) {
                if (act.getId() == reg.getActivityId()) {
                    actName = act.getName();
                    break;
                }
            }

            if ("ACCEPTED".equals(reg.getStatus())) {
                Label notif = new Label("✅ Your registration for "
                        + actName + " has been ACCEPTED!");
                notif.setStyle(
                        "-fx-background-color: #D1FAE5; " +
                                "-fx-text-fill: #065F46; " +
                                "-fx-padding: 10 15; " +
                                "-fx-background-radius: 6; " +
                                "-fx-font-weight: bold;");
                notif.setMaxWidth(Double.MAX_VALUE);
                notifBox.getChildren().add(notif);
                hasNotif = true;
            } else if ("REJECTED".equals(reg.getStatus())) {
                Label notif = new Label("❌ Your registration for "
                        + actName + " has been REJECTED.");
                notif.setStyle(
                        "-fx-background-color: #FEE2E2; " +
                                "-fx-text-fill: #991B1B; " +
                                "-fx-padding: 10 15; " +
                                "-fx-background-radius: 6; " +
                                "-fx-font-weight: bold;");
                notif.setMaxWidth(Double.MAX_VALUE);
                notifBox.getChildren().add(notif);
                hasNotif = true;
            }
        }

        if (hasNotif) {
            Label notifTitle = new Label("🔔 Notifications");
            notifTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            contentArea.getChildren().addAll(notifTitle, notifBox);
        }
        VBox list = new VBox(15);
        for (Registration reg : controller.getUserRegistrations()) {
            HBox item = new HBox(20);
            item.getStyleClass().add("card");
            item.setAlignment(Pos.CENTER_LEFT);

            Activity act = null;
            for (Activity a : controller.getAvailableActivities()) {
                if (a.getId() == reg.getActivityId()) {
                    act = a;
                    break;
                }
            }

            Label actName = new Label(act != null ? act.getName() : "Unknown Activity");
            actName.setPrefWidth(150);
            actName.setStyle("-fx-font-weight: bold;");

            Label status = new Label("Status: " + reg.getStatus());
            String statusColor = switch (reg.getStatus()) {
                case "ACCEPTED" -> "green";
                case "REJECTED" -> "red";
                default -> "orange";
            };
            status.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-weight: bold;");

            Button cancelBtn = new Button("Cancel");
            cancelBtn.getStyleClass().addAll("modern-button", "btn-danger");
            cancelBtn.setOnAction(e -> {
                try {
                    controller.cancelRegistration(reg.getActivityId());
                    showSuccess("Registration cancelled successfully.");
                    switchSection("Registrations");
                } catch (Exception ex) {
                    showError("Error", ex.getMessage());
                }
            });

            item.getChildren().addAll(actName, status, new Region(), cancelBtn);
            HBox.setHgrow(item.getChildren().get(2), Priority.ALWAYS);
            list.getChildren().add(item);
        }

        if (list.getChildren().isEmpty()) {
            list.getChildren().add(new Label("You haven't registered for any activities yet."));
        }

        contentArea.getChildren().add(list);
    }

    private void showProfile() {
        contentArea.getChildren().clear();

        Label title = new Label("My Profile 👤");
        title.getStyleClass().add("title");

        var user = controller.getCurrentUser();

        VBox profileCard = new VBox(15);
        profileCard.getStyleClass().add("card");
        profileCard.setMaxWidth(500);
        profileCard.setStyle(
                "-fx-background-radius: 16;" +
                        "-fx-padding: 25;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 12, 0, 0, 4);");

        Label name = new Label(
                (user != null ? user.getNom() : "") + " " +
                        (user != null ? user.getPrenom() : ""));
        name.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label role = new Label("MEMBER ACCOUNT");
        role.setStyle("-fx-text-fill: #6B7280; -fx-font-size: 12px; -fx-letter-spacing: 1px;");

        VBox infoBox = new VBox(10);
        Label username = new Label("👤 Username: " + (user != null ? user.getUsername() : "-"));
        Label email = new Label("📧 Email: " + (user != null ? user.getEmail() : "-"));
        Label phone = new Label("📱 Phone: " + (user != null ? user.getPhone() : "-"));

        username.setStyle("-fx-font-size: 14px; -fx-text-fill: #374151;");
        email.setStyle("-fx-font-size: 14px; -fx-text-fill: #374151;");
        phone.setStyle("-fx-font-size: 14px; -fx-text-fill: #374151;");

        infoBox.getChildren().addAll(username, email, phone);

        profileCard.getChildren().addAll(
                role,
                name,
                new javafx.scene.control.Separator(),
                infoBox);

        contentArea.getChildren().addAll(title, profileCard);
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private HBox createProfileRow(String label, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);

        Label l = new Label(label + ":");
        l.setStyle("-fx-text-fill: #6B7280; -fx-font-weight: bold; -fx-min-width: 120;");

        Label v = new Label(value);
        v.setStyle("-fx-text-fill: #111827; -fx-font-weight: normal;");

        row.getChildren().addAll(l, v);
        return row;
    }
}
