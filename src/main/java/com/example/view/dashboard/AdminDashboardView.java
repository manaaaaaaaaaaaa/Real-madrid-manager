package com.example.view.dashboard;

import java.util.List;

import com.example.controller.AdminController;
import com.example.model.Activity;
import com.example.model.Registration;
import com.example.model.User;
import com.example.service.PdfService;
import com.example.view.components.Sidebar;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/*
1️⃣ ADMIN DASHBOARD
2️⃣ DYNAMIC SECTION SWITCHING
3️⃣ FULL CRUD FOR MEMBERS, ACTIVITIES, REGISTRATIONS
*/

public class AdminDashboardView {

    private AdminController controller;
    private BorderPane root = new BorderPane();
    private VBox contentArea = new VBox(30);

    public AdminDashboardView(AdminController controller) {
        this.controller = controller;
        contentArea.setStyle("-fx-padding: 40;");
    }

    public BorderPane getView() {
        root.setLeft(new Sidebar("ADMIN", this::switchSection, controller::handleLogout));
        switchSection("Dashboard");

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: white; -fx-background: white;");

        root.setCenter(scrollPane);
        return root;
    }

    private void switchSection(String section) {
        contentArea.getChildren().clear();

        Label title = new Label(section + " 💼");
        title.getStyleClass().add("title");
        contentArea.getChildren().add(title);

        switch (section) {
            case "Dashboard":
                HBox stats = createStatsCards();
                javafx.scene.control.ScrollPane statsScroll = new javafx.scene.control.ScrollPane(stats);
                statsScroll.setFitToWidth(true);
                statsScroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
                statsScroll.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
                statsScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
                contentArea.getChildren().addAll(statsScroll, createMonitoringSection());
                break;
            case "Members":
                contentArea.getChildren().add(createMembersTable());
                break;
            case "Activities":
                contentArea.getChildren().add(createActivitiesTable());
                break;
            case "Registrations":
                contentArea.getChildren().add(createRegistrationsTable());
                break;
            case "Statistics":
                contentArea.getChildren().add(createStatisticsSection());
                break;
        }
    }

    // --- MONITORING ---
    private VBox createMonitoringSection() {
        VBox box = new VBox(25);

        Label sub = new Label("System Insights 📊");
        sub.getStyleClass().add("step-title");

        HBox monitoring = new HBox(30);
        monitoring.setAlignment(Pos.TOP_LEFT);

        VBox bookedCard = new VBox(15);
        bookedCard.getStyleClass().add("card");
        bookedCard.setMinWidth(300);
        Label bookedTitle = new Label("🚩 Fully Booked Activities");
        bookedTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #EF4444;");
        bookedCard.getChildren().add(bookedTitle);

        List<Activity> fullyBooked = controller.getFullyBookedActivities();
        if (fullyBooked.isEmpty()) {
            bookedCard.getChildren().add(new Label("All activities have remaining spots."));
        } else {
            for (Activity a : fullyBooked) {
                bookedCard.getChildren().add(new Label("• " + a.getName()));
            }
        }

        VBox activeCard = new VBox(15);
        activeCard.getStyleClass().add("card");
        activeCard.setMinWidth(300);
        Label activeTitle = new Label("🏆 Most Active Members");
        activeTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #00529F;");
        activeCard.getChildren().add(activeTitle);

        List<User> mostActive = controller.getMostActiveMembers();
        for (User u : mostActive) {
            Label memberLabel = new Label("⭐ " + u.getNom() + " " + u.getPrenom());
            activeCard.getChildren().add(memberLabel);
        }

        monitoring.getChildren().addAll(bookedCard, activeCard);
        box.getChildren().addAll(sub, monitoring);
        return box;
    }

    private HBox createStatsCards() {
        HBox box = new HBox(25);
        box.getChildren().addAll(
                createCard("Total Members", String.valueOf(controller.getTotalMembers()), "#00529F"),
                createCard("Total Activities", String.valueOf(controller.getTotalActivities()), "#FEBE10"),
                createCard("Pending Regs", String.valueOf(controller.getPendingRegistrationsCount()), "#EF4444"));
        return box;
    }

    private VBox createCard(String title, String value, String color) {
        VBox card = new VBox(8);
        card.getStyleClass().add("stat-card");
        card.setStyle("-fx-border-color: transparent transparent transparent " + color + ";");
        card.setPrefWidth(220);

        Label t = new Label(title);
        t.getStyleClass().add("text-muted");
        t.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-transform: uppercase;");

        Label v = new Label(value);
        v.setStyle("-fx-font-size: 28px; -fx-font-weight: 900; -fx-text-fill: #1A1A1A;");

        card.getChildren().addAll(t, v);
        return card;
    }

    // --- MEMBERS ---
private VBox createMembersTable() {
    Button addBtn = new Button("+ Add New Member");
    addBtn.getStyleClass().addAll("modern-button", "btn-primary");
    addBtn.setOnAction(e -> showMemberDialog(null));

    FlowPane grid = new FlowPane();
    grid.setHgap(14);
    grid.setVgap(14);
    grid.setPrefWrapLength(900);

    List<User> members = controller.getMembers();

    for (User user : members) {
        VBox card = new VBox(12);
        card.setStyle("-fx-background-color: white; -fx-border-color: #E5E7EB; " +
                "-fx-border-width: 1; -fx-border-radius: 12; -fx-background-radius: 12; " +
                "-fx-padding: 18; -fx-pref-width: 270;");

        // --- HEADER: avatar + name + status ---
        String initials = "";
        if (user.getNom() != null && !user.getNom().isEmpty())
            initials += user.getNom().substring(0, 1).toUpperCase();
        if (user.getPrenom() != null && !user.getPrenom().isEmpty())
            initials += user.getPrenom().substring(0, 1).toUpperCase();

        String[] avatarColors = {
            "#EFF6FF:#1D4ED8", "#FFF7ED:#C2410C", "#F0FDF4:#15803D",
            "#FDF4FF:#7E22CE", "#FFF1F2:#BE123C", "#ECFDF5:#065F46"
        };
        String[] colors = avatarColors[Math.abs(user.getId() % avatarColors.length)].split(":");
        String avatarBg = colors[0];
        String avatarFg = colors[1];

        javafx.scene.layout.StackPane avatar = new javafx.scene.layout.StackPane();
        avatar.setStyle("-fx-background-color: " + avatarBg + "; -fx-background-radius: 50; " +
                "-fx-min-width: 44; -fx-min-height: 44; -fx-max-width: 44; -fx-max-height: 44;");
        Label initialsLabel = new Label(initials.isEmpty() ? "?" : initials);
        initialsLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + avatarFg + ";");
        avatar.getChildren().add(initialsLabel);

        VBox nameBox = new VBox(2);
        HBox.setHgrow(nameBox, Priority.ALWAYS);
        Label fullName = new Label(user.getNom() + " " + user.getPrenom());
        fullName.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        Label usernameLabel = new Label("@" + user.getUsername());
        usernameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #9CA3AF;");
        nameBox.getChildren().addAll(fullName, usernameLabel);

        String statusVal = user.getStatus() != null ? user.getStatus() : "MEMBER";
        Label statusBadge = new Label(statusVal);
        String statusStyle = "-fx-font-size: 11px; -fx-font-weight: bold; " +
                "-fx-padding: 2 9 2 9; -fx-background-radius: 20; ";
        statusBadge.setStyle(statusStyle + "-fx-background-color: #D1FAE5; -fx-text-fill: #065F46;");

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(avatar, nameBox, statusBadge);

        // --- DIVIDER ---
        javafx.scene.control.Separator div1 = new javafx.scene.control.Separator();

        // --- INFO ROWS ---
        VBox infoBox = new VBox(6);

        infoBox.getChildren().addAll(
            makeInfoRow("Email", user.getEmail() != null ? user.getEmail() : "—"),
            makeInfoRow("Number", user.getPhone() != null ? user.getPhone() : "—"),
            makeInfoRow("Address", user.getAddress() != null ? user.getAddress() : "—"),
            makeInfoRow("Date Of Birth", (user.getDateOfBirth() != null && !user.getDateOfBirth().isEmpty()
                    ? "Born " + user.getDateOfBirth() : "—")
                    + "  ·  " + user.getWeight() + " kg")
        );

        // --- DIVIDER ---
        javafx.scene.control.Separator div2 = new javafx.scene.control.Separator();

        // --- FOOTER BUTTONS ---
        Button editBtn = new Button("✏  Edit");
        String editNormal = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: white; -fx-border-color: #D1D5DB; -fx-text-fill: #374151;";
        String editHover = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: #F9FAFB; -fx-border-color: #D1D5DB; -fx-text-fill: #111827;";
        addHoverEffect(editBtn, editNormal, editHover);
        HBox.setHgrow(editBtn, Priority.ALWAYS);
        editBtn.setMaxWidth(Double.MAX_VALUE);
        editBtn.setOnAction(e -> showMemberDialog(user));

        Button deleteBtn = new Button("🗑  Delete");
        String delNormalM = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: white; -fx-border-color: #FCA5A5; -fx-text-fill: #991B1B;";
        String delHoverM = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: #FEE2E2; -fx-border-color: #EF4444; -fx-text-fill: #7F1D1D;";
        addHoverEffect(deleteBtn, delNormalM, delHoverM);
        HBox.setHgrow(deleteBtn, Priority.ALWAYS);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnAction(event -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Member");
            confirm.setHeaderText(null);
            confirm.setContentText("Are you sure you want to delete "
                    + user.getNom() + " " + user.getPrenom() + "?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        controller.deleteMember(user.getId());
                        switchSection("Members");
                    } catch (Exception ex) {
                        showError("Error", ex.getMessage());
                    }
                }
            });
        });

        Button pdfBtn = new Button("📄  PDF");
        String pdfNormal = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: #F9FAFB; -fx-border-color: #E5E7EB; -fx-text-fill: #6B7280;";
        String pdfHover = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: #F3F4F6; -fx-border-color: #E5E7EB; -fx-text-fill: #374151;";
        addHoverEffect(pdfBtn, pdfNormal, pdfHover);
        HBox.setHgrow(pdfBtn, Priority.ALWAYS);
        pdfBtn.setMaxWidth(Double.MAX_VALUE);
        pdfBtn.setOnAction(event -> {
            try {
                PdfService pdfService = new PdfService();
                String path = pdfService.generateMemberCard(user);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("PDF Generated");
                alert.setHeaderText(null);
                alert.setContentText("Member card saved to:\n" + path);
                alert.showAndWait();
            } catch (Exception ex) {
                showError("PDF Error", ex.getMessage());
            }
        });

        HBox footer = new HBox(7, editBtn, deleteBtn, pdfBtn);
        footer.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(header, div1, infoBox, div2, footer);
        grid.getChildren().add(card);
    }

    if (members.isEmpty()) {
        Label empty = new Label("No members yet. Add your first one!");
        empty.setStyle("-fx-font-size: 14px; -fx-text-fill: #9CA3AF; -fx-padding: 40;");
        grid.getChildren().add(empty);
    }

    return new VBox(12, addBtn, grid);
}

private HBox makeInfoRow(String emoji, String text) {
    Label icon = new Label(emoji);
    icon.setStyle("-fx-font-size: 13px; -fx-min-width: 20;");
    Label value = new Label(text);
    value.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280;");
    value.setWrapText(true);
    HBox row = new HBox(8, icon, value);
    row.setAlignment(Pos.CENTER_LEFT);
    return row;
}

    private void styleField(javafx.scene.layout.Region field) {
        field.setPrefWidth(250);
    }

    private void showMemberDialog(User user) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(user == null ? "Add Member" : "Edit Member");

        javafx.scene.layout.GridPane form = new javafx.scene.layout.GridPane();
        form.setHgap(20);
        form.setVgap(15);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: white;");

        TextField username = new TextField(user != null ? user.getUsername() : "");
        com.example.view.components.ValidatedField vfUsername = new com.example.view.components.ValidatedField(
                username, "Username", "Required field", com.example.util.ValidationUtils::isNotEmpty);

        TextField pass = new TextField(user != null ? user.getPassword() : "");
        com.example.view.components.ValidatedField vfPass = new com.example.view.components.ValidatedField(
                pass, "Password", "Min 6 chars, 1 number", com.example.util.ValidationUtils::isStrongPassword);

        TextField nom = new TextField(user != null ? user.getNom() : "");
        com.example.view.components.ValidatedField vfNom = new com.example.view.components.ValidatedField(
                nom, "Name", "Required field", com.example.util.ValidationUtils::isNotEmpty);

        TextField prenom = new TextField(user != null ? user.getPrenom() : "");
        com.example.view.components.ValidatedField vfPrenom = new com.example.view.components.ValidatedField(
                prenom, "Surname", "Required field", com.example.util.ValidationUtils::isNotEmpty);

        TextField email = new TextField(user != null ? user.getEmail() : "");
        com.example.view.components.ValidatedField vfEmail = new com.example.view.components.ValidatedField(
                email, "Email", "Invalid email format", com.example.util.ValidationUtils::isValidEmail);

        TextField phone = new TextField(user != null ? user.getPhone() : "");
        phone.setTextFormatter(com.example.util.ValidationUtils.getNumericFormatter());
        com.example.view.components.ValidatedField vfPhone = new com.example.view.components.ValidatedField(
                phone, "Phone", "Digits only", com.example.util.ValidationUtils::isValidPhone);

        TextField address = new TextField(user != null ? user.getAddress() : "");
        com.example.view.components.ValidatedField vfAddress = new com.example.view.components.ValidatedField(
                address, "Address", "Required field", com.example.util.ValidationUtils::isNotEmpty);

        DatePicker dob = new DatePicker();
        dob.setEditable(false);
        if (user != null && user.getDateOfBirth() != null && !user.getDateOfBirth().isEmpty()) {
            try {
                dob.setValue(java.time.LocalDate.parse(user.getDateOfBirth()));
            } catch (Exception ignored) {}
        }
        com.example.view.components.ValidatedField vfDob = new com.example.view.components.ValidatedField(
                dob, "Date of Birth", "Required field", com.example.util.ValidationUtils::isNotEmpty);

        TextField weight = new TextField(user != null ? String.valueOf(user.getWeight()) : "");
        weight.setTextFormatter(com.example.util.ValidationUtils.getDecimalFormatter());
        com.example.view.components.ValidatedField vfWeight = new com.example.view.components.ValidatedField(
                weight, "Weight (kg)", "Invalid weight", com.example.util.ValidationUtils::isValidDouble);

        styleField(vfUsername);
        styleField(vfPass);
        styleField(vfNom);
        styleField(vfPrenom);
        styleField(vfEmail);
        styleField(vfPhone);
        styleField(vfAddress);
        styleField(vfDob);
        styleField(vfWeight);

        Button save = new Button("Save Member");
        save.getStyleClass().addAll("modern-button", "btn-primary");
        save.setDisable(true);

        javafx.beans.binding.BooleanBinding formValid = vfUsername.isValidProperty()
                .and(vfPass.isValidProperty())
                .and(vfNom.isValidProperty())
                .and(vfPrenom.isValidProperty())
                .and(vfEmail.isValidProperty())
                .and(vfPhone.isValidProperty())
                .and(vfAddress.isValidProperty())
                .and(vfDob.isValidProperty())
                .and(vfWeight.isValidProperty());

        save.disableProperty().bind(formValid.not());

        save.setOnAction(e -> {
            if (!formValid.get()) {
                vfUsername.triggerShake();
                vfPass.triggerShake();
                vfNom.triggerShake();
                vfPrenom.triggerShake();
                vfEmail.triggerShake();
                vfPhone.triggerShake();
                vfAddress.triggerShake();
                vfDob.triggerShake();
                vfWeight.triggerShake();
                return;
            }
            try {
                String dobVal = dob.getValue() != null ? dob.getValue().toString() : "";
                double weightValue = Double.parseDouble(weight.getText().trim());

                if (user == null) {
                    User newUser = new User(
                            username.getText().trim(), pass.getText().trim(), "MEMBER",
                            email.getText().trim(), phone.getText().trim(), address.getText().trim(),
                            nom.getText().trim(), prenom.getText().trim(), dobVal, weightValue);
                    newUser.setFirstLogin(true);
                    controller.addMember(newUser);
                } else {
                    user.setUsername(username.getText().trim());
                    user.setPassword(pass.getText().trim());
                    user.setNom(nom.getText().trim());
                    user.setPrenom(prenom.getText().trim());
                    user.setEmail(email.getText().trim());
                    user.setPhone(phone.getText().trim());
                    user.setAddress(address.getText().trim());
                    user.setDateOfBirth(dobVal);
                    user.setWeight(weightValue);
                    controller.updateMember(user);
                }

                stage.close();
                showSuccess(user == null ? "Member added successfully!" : "Member updated successfully!");
                switchSection("Members");

            } catch (Exception ex) {
                showError("Validation Error", ex.getMessage());
            }
        });

        Label titleLabel = new Label(stage.getTitle());
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        int row = 0;
        form.add(titleLabel, 0, row, 2, 1);
        row++;
        form.add(vfUsername, 0, row);
        form.add(vfNom, 1, row);
        row++;
        form.add(vfPass, 0, row);
        form.add(vfPrenom, 1, row);
        row++;
        form.add(vfEmail, 0, row);
        form.add(vfPhone, 1, row);
        row++;
        form.add(vfAddress, 0, row);
        form.add(vfDob, 1, row);
        row++;
        form.add(vfWeight, 0, row);
        row++;
        form.add(save, 0, row, 2, 1);
        javafx.scene.layout.GridPane.setHalignment(save, javafx.geometry.HPos.CENTER);

        Scene scene = new Scene(form, 650, 600);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        } catch (Exception ignored) {}
        stage.setScene(scene);
        stage.show();
    }

    // --- ACTIVITIES ---

private VBox createActivitiesTable() {
    Button addBtn = new Button("+ Create Activity");
    addBtn.getStyleClass().addAll("modern-button", "btn-primary");
    addBtn.setOnAction(e -> showActivityDialog(null));

    FlowPane grid = new FlowPane();
    grid.setHgap(14);
    grid.setVgap(14);
    grid.setPrefWrapLength(900);

    List<Activity> activities = controller.getActivities();

    for (Activity activity : activities) {
        int filled = controller.getParticipantsCount(activity.getId());
        int capacity = activity.getCapacity();
        int remaining = capacity - filled;
        boolean isFull = remaining <= 0;
        double fillRatio = capacity > 0 ? (double) filled / capacity : 0;

        // --- CARD CONTAINER ---
        VBox card = new VBox(12);
        card.setStyle("-fx-background-color: white; -fx-border-color: #E5E7EB; " +
                "-fx-border-width: 1; -fx-border-radius: 12; -fx-background-radius: 12; " +
                "-fx-padding: 18; -fx-pref-width: 280;");

        // --- HEADER: icon + name + badge ---
        HBox header = new HBox(12);
        header.setAlignment(Pos.TOP_LEFT);

        // Icon box
        javafx.scene.layout.StackPane iconBox = new javafx.scene.layout.StackPane();
        iconBox.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 10; " +
                "-fx-min-width: 40; -fx-min-height: 40; -fx-max-width: 40; -fx-max-height: 40;");
        Label icon = new Label("🏃");
        icon.setStyle("-fx-font-size: 18px;");
        iconBox.getChildren().add(icon);

        VBox nameBox = new VBox(2);
        HBox.setHgrow(nameBox, Priority.ALWAYS);
        Label nameLabel = new Label(activity.getName());
        nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        nameLabel.setWrapText(true);
        Label descLabel = new Label(activity.getDescription());
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #9CA3AF;");
        descLabel.setWrapText(true);
        nameBox.getChildren().addAll(nameLabel, descLabel);

        // Status badge
        Label badge = new Label(isFull ? "Full" : "Open");
        String badgeStyle = "-fx-font-size: 11px; -fx-font-weight: bold; " +
                "-fx-padding: 3 10 3 10; -fx-background-radius: 20; ";
        badge.setStyle(badgeStyle + (isFull
                ? "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;"
                : "-fx-background-color: #D1FAE5; -fx-text-fill: #065F46;"));

        header.getChildren().addAll(iconBox, nameBox, badge);

        // --- CAPACITY BAR ---
        VBox capSection = new VBox(5);

        HBox capRow = new HBox();
        capRow.setAlignment(Pos.CENTER_LEFT);
        Label capLeft = new Label("👥  Capacity");
        capLeft.setStyle("-fx-font-size: 12px; -fx-text-fill: #6B7280;");
        HBox.setHgrow(capLeft, Priority.ALWAYS);
        Label capRight = new Label(filled + " / " + capacity + " filled");
        capRight.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        capRow.getChildren().addAll(capLeft, capRight);

        // Progress bar background
        javafx.scene.layout.StackPane barBg = new javafx.scene.layout.StackPane();
        barBg.setStyle("-fx-background-color: #F3F4F6; -fx-background-radius: 99; " +
                "-fx-min-height: 5; -fx-max-height: 5; -fx-pref-height: 5;");
        barBg.setPrefWidth(Double.MAX_VALUE);

        // Progress bar fill
        String barColor = isFull ? "#EF4444" : (fillRatio >= 0.75 ? "#F59E0B" : "#10B981");
        javafx.scene.layout.Region barFill = new javafx.scene.layout.Region();
        barFill.setStyle("-fx-background-color: " + barColor + "; -fx-background-radius: 99;");

        // Bind fill width after layout
        barBg.widthProperty().addListener((obs, oldW, newW) -> {
            barFill.setPrefWidth(newW.doubleValue() * Math.min(fillRatio, 1.0));
        });
        barBg.getChildren().add(barFill);
        javafx.scene.layout.StackPane.setAlignment(barFill, Pos.CENTER_LEFT);

        Label remainLabel = new Label(isFull ? "No spots remaining"
                : remaining + " spot" + (remaining == 1 ? "" : "s") + " remaining");
        remainLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: "
                + (isFull ? "#EF4444; -fx-font-weight: bold;" : "#9CA3AF;"));
        remainLabel.setAlignment(Pos.CENTER_RIGHT);
        remainLabel.setMaxWidth(Double.MAX_VALUE);
        HBox remainRow = new HBox(remainLabel);
        remainRow.setAlignment(Pos.CENTER_RIGHT);

        capSection.getChildren().addAll(capRow, barBg, remainRow);

        // --- SCHEDULE PILLS ---
        HBox schedRow = new HBox(6);
        schedRow.setAlignment(Pos.CENTER_LEFT);

        String schedule = activity.getSchedule() != null ? activity.getSchedule() : "";
        String days = "";
        String time = "";

        // Parse "Monday, Wednesday 09:00-10:00"
        if (schedule.contains(" ")) {
            int lastSpace = schedule.lastIndexOf(" ");
            String possibleTime = schedule.substring(lastSpace + 1);
            if (possibleTime.matches("\\d{2}:\\d{2}-\\d{2}:\\d{2}")) {
                days = schedule.substring(0, lastSpace);
                time = possibleTime;
            } else {
                days = schedule;
            }
        } else {
            days = schedule;
        }

        if (!days.isEmpty()) {
            Label dayPill = new Label("📅  " + days);
            dayPill.setStyle("-fx-font-size: 11px; -fx-background-color: #F9FAFB; " +
                    "-fx-border-color: #E5E7EB; -fx-border-width: 0.5; " +
                    "-fx-border-radius: 20; -fx-background-radius: 20; " +
                    "-fx-padding: 3 9 3 9; -fx-text-fill: #6B7280;");
            schedRow.getChildren().add(dayPill);
        }

        if (!time.isEmpty()) {
            Label timePill = new Label("🕐  " + time);
            timePill.setStyle("-fx-font-size: 11px; -fx-background-color: #F9FAFB; " +
                    "-fx-border-color: #E5E7EB; -fx-border-width: 0.5; " +
                    "-fx-border-radius: 20; -fx-background-radius: 20; " +
                    "-fx-padding: 3 9 3 9; -fx-text-fill: #6B7280;");
            schedRow.getChildren().add(timePill);
        }

        // --- FOOTER BUTTONS ---
        HBox footer = new HBox(7);
        footer.setStyle("-fx-border-color: transparent transparent transparent transparent; " +
                "-fx-padding: 8 0 0 0; -fx-border-width: 0;");
        footer.setAlignment(Pos.CENTER_LEFT);

        // Divider line above footer
        javafx.scene.control.Separator sep = new javafx.scene.control.Separator();

        Button editBtn = new Button("✏  Edit");
        String aEditNormal = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: white; -fx-border-color: #D1D5DB; -fx-text-fill: #374151;";
        String aEditHover = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: #F9FAFB; -fx-border-color: #D1D5DB; -fx-text-fill: #111827;";
        addHoverEffect(editBtn, aEditNormal, aEditHover);
        editBtn.setOnAction(e -> showActivityDialog(activity));
        HBox.setHgrow(editBtn, Priority.ALWAYS);
        editBtn.setMaxWidth(Double.MAX_VALUE);

        Button deleteBtn = new Button("🗑  Delete");
        String aDelNormal = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: white; -fx-border-color: #FCA5A5; -fx-text-fill: #991B1B;";
        String aDelHover = "-fx-font-size: 12px; -fx-padding: 5 14 5 14; -fx-background-radius: 7; " +
            "-fx-border-radius: 7; -fx-border-width: 0.5; -fx-cursor: hand; " +
            "-fx-background-color: #FEE2E2; -fx-border-color: #EF4444; -fx-text-fill: #7F1D1D;";
        addHoverEffect(deleteBtn, aDelNormal, aDelHover);
        HBox.setHgrow(deleteBtn, Priority.ALWAYS);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);

        deleteBtn.setOnAction(event -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Activity");
            confirm.setHeaderText(null);
            confirm.setContentText("Are you sure you want to delete \"" + activity.getName() + "\"?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        controller.deleteActivity(activity.getId());
                        switchSection("Activities");
                    } catch (Exception ex) {
                        showError("Error", ex.getMessage());
                    }
                }
            });
        });

        footer.getChildren().addAll(editBtn, deleteBtn);
        card.getChildren().addAll(header, capSection, schedRow, sep, footer);
        grid.getChildren().add(card);
    }

    if (activities.isEmpty()) {
        Label empty = new Label("No activities yet. Create your first one!");
        empty.setStyle("-fx-font-size: 14px; -fx-text-fill: #9CA3AF; -fx-padding: 40;");
        grid.getChildren().add(empty);
    }

return new VBox(12, addBtn, grid);
}

    private void showActivityDialog(Activity activity) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(activity == null ? "Add Activity" : "Edit Activity");

        javafx.scene.layout.GridPane form = new javafx.scene.layout.GridPane();
        form.setHgap(20);
        form.setVgap(15);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: white;");

        Label title = new Label(activity == null ? "Add New Activity" : "Edit Activity");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField name = new TextField(activity != null ? activity.getName() : "");
        com.example.view.components.ValidatedField vfName = new com.example.view.components.ValidatedField(
                name, "Activity Name", "Required field", com.example.util.ValidationUtils::isNotEmpty);

        TextField desc = new TextField(activity != null ? activity.getDescription() : "");
        com.example.view.components.ValidatedField vfDesc = new com.example.view.components.ValidatedField(
                desc, "Description", "Required field", com.example.util.ValidationUtils::isNotEmpty);

        Spinner<Integer> cap = new Spinner<>(1, 1000, activity != null ? activity.getCapacity() : 20);
        cap.setEditable(true);
        com.example.view.components.ValidatedField vfCap = new com.example.view.components.ValidatedField(
                cap, "Capacity", "Must be > 0", val -> {
                    try { return Integer.parseInt(val) > 0; }
                    catch (Exception e) { return false; }
                });

        styleField(vfName);
        styleField(vfDesc);
        styleField(vfCap);

        Label dayLabel = new Label("Select Day(s):");
        dayLabel.setStyle("-fx-font-weight: bold;");

        String[] dayNames = { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday" };
        javafx.scene.control.CheckBox[] checkBoxes = new javafx.scene.control.CheckBox[7];

        HBox daysRow1 = new HBox(10);
        HBox daysRow2 = new HBox(10);

        String existingDays = "";
        if (activity != null && activity.getSchedule() != null) {
            String[] parts = activity.getSchedule().split(" (?=\\d)");
            if (parts.length > 0) existingDays = parts[0];
        }

        for (int i = 0; i < dayNames.length; i++) {
            checkBoxes[i] = new javafx.scene.control.CheckBox(dayNames[i]);
            if (existingDays.contains(dayNames[i])) checkBoxes[i].setSelected(true);
            if (i < 4) daysRow1.getChildren().add(checkBoxes[i]);
            else daysRow2.getChildren().add(checkBoxes[i]);
        }

        Label timeLabel = new Label("Select Time:");
        timeLabel.setStyle("-fx-font-weight: bold;");

        ComboBox<String> startHour = new ComboBox<>();
        ComboBox<String> startMin = new ComboBox<>();
        ComboBox<String> endHour = new ComboBox<>();
        ComboBox<String> endMin = new ComboBox<>();

        for (int h = 0; h < 24; h++) {
            startHour.getItems().add(String.format("%02d", h));
            endHour.getItems().add(String.format("%02d", h));
        }
        startMin.getItems().addAll("00", "15", "30", "45");
        endMin.getItems().addAll("00", "15", "30", "45");

        startHour.setPromptText("HH");
        startMin.setPromptText("MM");
        endHour.setPromptText("HH");
        endMin.setPromptText("MM");

        if (activity != null && activity.getSchedule() != null) {
            try {
                String sched = activity.getSchedule();
                String timePart = sched.replaceAll(".*?(\\d{2}:\\d{2}-\\d{2}:\\d{2}).*", "$1");
                String[] times = timePart.split("-");
                if (times.length == 2) {
                    String[] startParts = times[0].split(":");
                    String[] endParts = times[1].split(":");
                    startHour.setValue(startParts[0]);
                    startMin.setValue(startParts[1]);
                    endHour.setValue(endParts[0]);
                    endMin.setValue(endParts[1]);
                }
            } catch (Exception ignored) {}
        }

        HBox timeRow = new HBox(8);
        timeRow.setAlignment(Pos.CENTER_LEFT);
        timeRow.getChildren().addAll(
                new Label("From:"), startHour, new Label(":"), startMin,
                new Label("  To:"), endHour, new Label(":"), endMin);

        Button save = new Button("Save Activity");
        save.getStyleClass().addAll("modern-button", "btn-primary");
        save.setPrefWidth(250);
        save.setDisable(true);

        javafx.beans.binding.BooleanBinding formValid = vfName.isValidProperty()
                .and(vfDesc.isValidProperty())
                .and(vfCap.isValidProperty());

        save.disableProperty().bind(formValid.not());

        save.setOnAction(e -> {
            if (!formValid.get()) {
                vfName.triggerShake();
                vfDesc.triggerShake();
                vfCap.triggerShake();
                return;
            }
            try {
                StringBuilder selectedDays = new StringBuilder();
                for (javafx.scene.control.CheckBox cb : checkBoxes) {
                    if (cb.isSelected()) {
                        if (selectedDays.length() > 0) selectedDays.append(", ");
                        selectedDays.append(cb.getText());
                    }
                }
                if (selectedDays.length() == 0) throw new Exception("Please select at least one day.");
                if (startHour.getValue() == null || startMin.getValue() == null)
                    throw new Exception("Please select a start time.");
                if (endHour.getValue() == null || endMin.getValue() == null)
                    throw new Exception("Please select an end time.");

                int startTotal = Integer.parseInt(startHour.getValue()) * 60 + Integer.parseInt(startMin.getValue());
                int endTotal = Integer.parseInt(endHour.getValue()) * 60 + Integer.parseInt(endMin.getValue());
                if (endTotal <= startTotal) throw new Exception("End time must be after start time.");

                int capacity = cap.getValue() != null ? cap.getValue() : 1;
                String time = startHour.getValue() + ":" + startMin.getValue()
                        + "-" + endHour.getValue() + ":" + endMin.getValue();
                String schedule = selectedDays.toString() + " " + time;

                if (activity == null) {
                    for (Activity a : controller.getActivities()) {
                        if (a.getName().equalsIgnoreCase(name.getText().trim()))
                            throw new Exception("Activity '" + name.getText() + "' already exists.");
                    }
                }

                for (Activity a : controller.getActivities()) {
                    if (activity != null && a.getId() == activity.getId()) continue;
                    if (a.getSchedule() != null && a.getSchedule().equalsIgnoreCase(schedule))
                        throw new Exception("Another activity already has this schedule: " + schedule);
                }

                if (activity == null) {
                    controller.addActivity(new Activity(
                            name.getText().trim(), desc.getText().trim(), capacity, schedule));
                } else {
                    activity.setName(name.getText().trim());
                    activity.setDescription(desc.getText().trim());
                    activity.setCapacity(capacity);
                    activity.setSchedule(schedule);
                    controller.updateActivity(activity);
                }

                stage.close();
                showSuccess(activity == null ? "Activity added successfully!" : "Activity updated successfully!");
                switchSection("Activities");

            } catch (Exception ex) {
                showError("Validation Error", ex.getMessage());
            }
        });

        int row = 0;
        form.add(title, 0, row, 2, 1); row++;
        form.add(vfName, 0, row);
        form.add(vfCap, 1, row); row++;
        form.add(vfDesc, 0, row, 2, 1);
        vfDesc.setPrefWidth(520); row++;
        form.add(dayLabel, 0, row, 2, 1); row++;
        form.add(daysRow1, 0, row, 2, 1); row++;
        form.add(daysRow2, 0, row, 2, 1); row++;
        form.add(timeLabel, 0, row, 2, 1); row++;
        form.add(timeRow, 0, row, 2, 1); row++;
        form.add(save, 0, row, 2, 1);
        javafx.scene.layout.GridPane.setHalignment(save, javafx.geometry.HPos.CENTER);

        Scene scene = new Scene(form, 560, 600);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        } catch (Exception ignored) {}
        stage.setScene(scene);
        stage.show();
    }

    // --- REGISTRATIONS ---
private VBox createRegistrationsTable() {
    VBox cardsContainer = new VBox(10);
    cardsContainer.setStyle("-fx-padding: 4 0 4 0;");

    List<Registration> registrations = controller.getRegistrations();

    Label countLabel = new Label(registrations.size() + " registrations");
    countLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B7280;");
    cardsContainer.getChildren().add(countLabel);

    for (Registration reg : registrations) {
        Activity activity = controller.getActivityById(reg.getActivityId());
        String activityName = activity != null ? activity.getName() : "Unknown Activity";
        int capacity = activity != null ? activity.getCapacity() : 0;
        int filled = activity != null ? controller.getParticipantsCount(activity.getId()) : 0;
        boolean isFull = filled >= capacity;

        // --- CARD ---
        HBox card = new HBox(14);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle("-fx-background-color: white; -fx-border-color: #E5E7EB; " +
                "-fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10; " +
                "-fx-padding: 14 18 14 18;");

        // ID
        Label idLabel = new Label("#" + reg.getId());
        idLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #9CA3AF; -fx-min-width: 32;");

        // Icon box
        javafx.scene.layout.StackPane iconBox = new javafx.scene.layout.StackPane();
        iconBox.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 8; " +
                "-fx-min-width: 36; -fx-min-height: 36; -fx-max-width: 36; -fx-max-height: 36;");
        Label iconLabel = new Label("🏃");
        iconLabel.setStyle("-fx-font-size: 16px;");
        iconBox.getChildren().add(iconLabel);

        // Info
        VBox info = new VBox(3);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label nameLabel = new Label(activityName);
        nameLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Label metaLabel = new Label("Member #" + reg.getUserId() + "   ·   " + filled + " / " + capacity + " spots filled");
        metaLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6B7280;");

        info.getChildren().addAll(nameLabel, metaLabel);

        // Status badge
        Label badge = new Label(reg.getStatus());
        String badgeStyle = "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3 10 3 10; " +
                "-fx-background-radius: 20; ";
        switch (reg.getStatus()) {
            case "PENDING":
                badgeStyle += "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E;";
                break;
            case "ACCEPTED":
                badgeStyle += "-fx-background-color: #D1FAE5; -fx-text-fill: #065F46;";
                break;
            case "REJECTED":
                badgeStyle += "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;";
                break;
            default:
                badgeStyle += "-fx-background-color: #F3F4F6; -fx-text-fill: #374151;";
        }
        badge.setStyle(badgeStyle);

        // Buttons
        Button appBtn = new Button("✓ Approve");
        Button rejBtn = new Button("✕ Reject");
        Button delBtn = new Button("🗑");

        String appNormal = "-fx-font-size: 12px; -fx-padding: 5 12 5 12; -fx-background-radius: 6; " +
            "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand; " +
            "-fx-background-color: white; -fx-border-color: #6EE7B7; -fx-text-fill: #065F46;";

        String appHover = "-fx-font-size: 12px; -fx-padding: 5 12 5 12; -fx-background-radius: 6; " +
            "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand; " +
            "-fx-background-color: #D1FAE5; -fx-border-color: #10B981; -fx-text-fill: #064E3B;";

        String rejNormal = "-fx-font-size: 12px; -fx-padding: 5 12 5 12; -fx-background-radius: 6; " +
            "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand; " +
            "-fx-background-color: white; -fx-border-color: #FCD34D; -fx-text-fill: #92400E;";

        String rejHover = "-fx-font-size: 12px; -fx-padding: 5 12 5 12; -fx-background-radius: 6; " +
            "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand; " +
            "-fx-background-color: #FEF3C7; -fx-border-color: #F59E0B; -fx-text-fill: #78350F;";

        String delNormal = "-fx-font-size: 13px; -fx-padding: 5 10 5 10; -fx-background-radius: 6; " +
            "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand; " +
            "-fx-background-color: white; -fx-border-color: #FCA5A5; -fx-text-fill: #991B1B;";

        String delHover = "-fx-font-size: 13px; -fx-padding: 5 10 5 10; -fx-background-radius: 6; " +
            "-fx-border-radius: 6; -fx-border-width: 1; -fx-cursor: hand; " +
            "-fx-background-color: #FEE2E2; -fx-border-color: #EF4444; -fx-text-fill: #7F1D1D;";

        addHoverEffect(appBtn, appNormal, appHover);
        addHoverEffect(rejBtn, rejNormal, rejHover);
        addHoverEffect(delBtn, delNormal, delHover);

        appBtn.setDisable(isFull && !"ACCEPTED".equals(reg.getStatus()));
        rejBtn.setDisable("REJECTED".equals(reg.getStatus()));

        if (isFull && !"ACCEPTED".equals(reg.getStatus())) {
            appBtn.setStyle(appBtn.getStyle() + "-fx-opacity: 0.4;");
        }

        appBtn.setOnAction(e -> {
            try {
            if (isFull && !"ACCEPTED".equals(reg.getStatus())) {
                showError("Activity Full", "Cannot accept more participants.");
                return;
            }
            controller.approveRegistration(reg.getId());
            showSuccess("Registration approved successfully!");
            switchSection("Registrations");
            } catch (Exception ex) {
            showError("Activity Full", ex.getMessage());
            }
        });

        rejBtn.setOnAction(e -> {
            try {
                controller.updateRegistrationStatus(reg.getId(), "REJECTED");
                showSuccess("Registration rejected.");
                switchSection("Registrations");
            } catch (Exception ex) {
                showError("Error", ex.getMessage());
            }
        });

        delBtn.setOnAction(event -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Registration");
            confirm.setHeaderText(null);
            confirm.setContentText("Delete this registration?");
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        controller.deleteRegistration(reg.getId());
                        switchSection("Registrations");
                    } catch (Exception ex) {
                        showError("Error", ex.getMessage());
                    }
                }
            });
        });

        HBox actions = new HBox(6, appBtn, rejBtn, delBtn);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(idLabel, iconBox, info, badge, actions);
        cardsContainer.getChildren().add(card);
    }

    ScrollPane scroll = new ScrollPane(cardsContainer);
    scroll.setFitToWidth(true);
    scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
    VBox.setVgrow(scroll, Priority.ALWAYS);

    return new VBox(scroll);
}

    // --- STATISTICS ---
    private VBox createStatisticsSection() {
        VBox section = new VBox(25);

        Label statusTitle = new Label("📊 Registration Status Breakdown");
        statusTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        long pending = controller.getPendingCount();
        long accepted = controller.getAcceptedCount();
        long rejected = controller.getRejectedCount();
        long total = pending + accepted + rejected;

        HBox statusCards = new HBox(20);
        statusCards.getChildren().addAll(
                createStatCard("⏳ Pending", String.valueOf(pending), "#F59E0B"),
                createStatCard("✅ Accepted", String.valueOf(accepted), "#10B981"),
                createStatCard("❌ Rejected", String.valueOf(rejected), "#EF4444"),
                createStatCard("📋 Total", String.valueOf(total), "#00529F"));

        Label popularTitle = new Label("🏆 Activities by Popularity");
        popularTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        VBox popularList = new VBox(10);
        popularList.setStyle("-fx-padding: 15; -fx-background-color: white; " +
                "-fx-border-color: #ddd; -fx-border-radius: 8;");

        List<Activity> sortedActivities = controller.getActivitiesByPopularity();

        if (sortedActivities.isEmpty()) {
            popularList.getChildren().add(new Label("No activities yet."));
        } else {
            int maxCount = controller.getRegistrationCountForActivity(sortedActivities.get(0).getId());
            if (maxCount == 0) maxCount = 1;

            int rank = 1;
            for (Activity a : sortedActivities) {
                int count = controller.getRegistrationCountForActivity(a.getId());

                HBox row = new HBox(15);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(5));

                String medal = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : "  " + rank + ".";
                Label rankLabel = new Label(medal);
                rankLabel.setPrefWidth(40);

                Label nameLabel = new Label(a.getName());
                nameLabel.setPrefWidth(120);
                nameLabel.setStyle("-fx-font-weight: bold;");

                javafx.scene.control.ProgressBar bar = new javafx.scene.control.ProgressBar();
                bar.setProgress((double) count / maxCount);
                bar.setPrefWidth(200);
                bar.setPrefHeight(20);
                bar.setStyle(rank == 1 ? "-fx-accent: #C9A227;" : "-fx-accent: #00529F;");

                Label countLabel = new Label(count + " registrations");
                countLabel.setStyle("-fx-text-fill: #6B7280;");

                Label capLabel = new Label("(capacity: " + a.getCapacity() + ")");
                capLabel.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 11px;");

                row.getChildren().addAll(rankLabel, nameLabel, bar, countLabel, capLabel);
                popularList.getChildren().add(row);

                if (rank < sortedActivities.size()) {
                    popularList.getChildren().add(new javafx.scene.control.Separator());
                }
                rank++;
            }
        }

        Label membersTitle = new Label("👥 Most Active Members");
        membersTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        VBox membersList = new VBox(10);
        membersList.setStyle("-fx-padding: 15; -fx-background-color: white; " +
                "-fx-border-color: #ddd; -fx-border-radius: 8;");

        List<User> activeMembers = controller.getMostActiveMembers();
        if (activeMembers.isEmpty()) {
            membersList.getChildren().add(new Label("No registrations yet."));
        } else {
            int mRank = 1;
            for (User u : activeMembers) {
                HBox row = new HBox(15);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(5));

                String medal = mRank == 1 ? "🥇" : mRank == 2 ? "🥈" : mRank == 3 ? "🥉" : "  " + mRank + ".";
                Label rankLabel = new Label(medal);
                rankLabel.setPrefWidth(40);

                Label memberName = new Label(u.getNom() + " " + u.getPrenom());
                memberName.setStyle("-fx-font-weight: bold;");
                memberName.setPrefWidth(200);

                Label username = new Label("@" + u.getUsername());
                username.setStyle("-fx-text-fill: #6B7280;");

                row.getChildren().addAll(rankLabel, memberName, username);
                membersList.getChildren().add(row);

                if (mRank < activeMembers.size()) {
                    membersList.getChildren().add(new javafx.scene.control.Separator());
                }
                mRank++;
            }
        }

        section.getChildren().addAll(
                statusTitle, statusCards,
                popularTitle, popularList,
                membersTitle, membersList);

        return section;
    }

    private VBox createStatCard(String title, String value, String color) {
        VBox card = new VBox(8);
        card.setStyle("-fx-padding: 15; -fx-background-color: white; " +
                "-fx-border-color: " + color + "; -fx-border-width: 0 0 0 4; " +
                "-fx-border-radius: 4;");
        card.setPrefWidth(160);

        Label t = new Label(title);
        t.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        Label v = new Label(value);
        v.setStyle("-fx-font-size: 28px; -fx-font-weight: 900; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(t, v);
        return card;
    }

    private <S, T> TableColumn<S, T> createColumn(String title, String property) {
        TableColumn<S, T> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        return col;
    }

    private void addHoverEffect(Button btn, String normalStyle, String hoverStyle) {
        btn.setStyle(normalStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(normalStyle));
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
}