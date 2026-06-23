package com.example.view.components;

import javafx.animation.TranslateTransition;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.function.Predicate;
import java.util.function.Supplier;

public class ValidatedField extends VBox {
    private final Control inputField;
    private final Label errorLabel;
    private final Label floatingLabel;
    private final Predicate<String> validator;
    private final BooleanProperty isValid = new SimpleBooleanProperty(false);
    private final Supplier<String> valueSupplier;

    public ValidatedField(Control inputField, String labelText, String errorMessage, Predicate<String> validator) {
        this.inputField = inputField;
        this.validator = validator;
        this.setSpacing(4);

        // Error Label
        errorLabel = new Label(errorMessage);
        errorLabel.setStyle("-fx-text-fill: #EF4444; -fx-font-size: 11px; -fx-font-weight: bold;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Floating Label setup
        floatingLabel = new Label(labelText);
        floatingLabel.setStyle("-fx-text-fill: #9CA3AF; -fx-background-color: transparent; -fx-padding: 0 4;");
        floatingLabel.setMouseTransparent(true);

        StackPane stackPane = new StackPane();
        stackPane.getChildren().addAll(inputField, floatingLabel);
        StackPane.setAlignment(floatingLabel, javafx.geometry.Pos.CENTER_LEFT);
        StackPane.setMargin(floatingLabel, new Insets(0, 0, 0, 10));

        this.getChildren().addAll(stackPane, errorLabel);
        
        // Base styling for the input
        inputField.setStyle("-fx-background-color: white; -fx-border-color: #D1D5DB; -fx-border-radius: 4; -fx-border-width: 1; -fx-padding: 8 10; -fx-font-size: 14px;");

        // Setup Value Supplier & listeners
        if (inputField instanceof TextField) {
            TextField tf = (TextField) inputField;
            valueSupplier = tf::getText;
            tf.textProperty().addListener((obs, oldV, newV) -> validate());
            tf.focusedProperty().addListener((obs, oldV, newV) -> updateFloatingLabel(newV, tf.getText()));
        } else if (inputField instanceof DatePicker) {
            DatePicker dp = (DatePicker) inputField;
            valueSupplier = () -> dp.getValue() != null ? dp.getValue().toString() : "";
            dp.valueProperty().addListener((obs, oldV, newV) -> validate());
            dp.focusedProperty().addListener((obs, oldV, newV) -> updateFloatingLabel(newV, dp.getValue() != null ? dp.getValue().toString() : ""));
            // For DatePicker editor text changes
            dp.getEditor().textProperty().addListener((obs, oldV, newV) -> validate());
            dp.getEditor().focusedProperty().addListener((obs, oldV, newV) -> updateFloatingLabel(newV, dp.getEditor().getText()));
        } else if (inputField instanceof Spinner) {
            Spinner<?> sp = (Spinner<?>) inputField;
            valueSupplier = () -> sp.getValue() != null ? sp.getValue().toString() : "";
            sp.valueProperty().addListener((obs, oldV, newV) -> validate());
            sp.focusedProperty().addListener((obs, oldV, newV) -> updateFloatingLabel(newV, sp.getValue() != null ? sp.getValue().toString() : ""));
        } else {
            valueSupplier = () -> "";
        }

        // Initial state
        validate();
    }

    private void updateFloatingLabel(boolean focused, String text) {
        boolean hasText = text != null && !text.isEmpty();
        if (focused || hasText) {
            floatingLabel.setTranslateY(-14);
            floatingLabel.setTranslateX(-6);
            floatingLabel.setStyle("-fx-text-fill: #00529F; -fx-background-color: white; -fx-padding: 0 4; -fx-font-size: 10px; -fx-font-weight: bold;");
        } else {
            floatingLabel.setTranslateY(0);
            floatingLabel.setTranslateX(0);
            floatingLabel.setStyle("-fx-text-fill: #9CA3AF; -fx-background-color: transparent; -fx-padding: 0 4; -fx-font-size: 14px;");
        }
    }

    public void validate() {
        String val = valueSupplier.get();
        boolean valid = validator.test(val);
        isValid.set(valid);

        boolean hasText = val != null && !val.isEmpty();

        if (!valid && hasText) {
            // Invalid state
            inputField.setStyle("-fx-background-color: white; -fx-border-color: #EF4444; -fx-border-radius: 4; -fx-border-width: 2; -fx-padding: 7 9; -fx-font-size: 14px;");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        } else if (valid) {
            // Valid state
            inputField.setStyle("-fx-background-color: white; -fx-border-color: #10B981; -fx-border-radius: 4; -fx-border-width: 2; -fx-padding: 7 9; -fx-font-size: 14px;");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        } else {
            // Default state
            inputField.setStyle("-fx-background-color: white; -fx-border-color: #D1D5DB; -fx-border-radius: 4; -fx-border-width: 1; -fx-padding: 8 10; -fx-font-size: 14px;");
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
        
        // Ensure floating label is correct
        updateFloatingLabel(inputField.isFocused(), val);
    }

    public void triggerShake() {
        if (!isValid.get()) {
            inputField.setStyle("-fx-background-color: white; -fx-border-color: #EF4444; -fx-border-radius: 4; -fx-border-width: 2; -fx-padding: 7 9; -fx-font-size: 14px;");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);

            TranslateTransition tt = new TranslateTransition(Duration.millis(50), this);
            tt.setByX(8f);
            tt.setCycleCount(6);
            tt.setAutoReverse(true);
            tt.play();
        }
    }

    public BooleanProperty isValidProperty() {
        return isValid;
    }
    
    public boolean isValid() {
        return isValid.get();
    }
    
    public Control getInputField() {
        return inputField;
    }
}
