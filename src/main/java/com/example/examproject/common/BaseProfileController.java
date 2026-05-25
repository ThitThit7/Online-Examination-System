package com.example.examproject.common;

import com.example.examproject.PasswordUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Window;

public abstract class BaseProfileController {

    protected void showMessage(Label label, String text, String color) {
        label.setText(text);
        label.setStyle("-fx-text-fill:" + color + ";");
    }

    protected boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$");
    }

    protected boolean isValidPassword(String password) {
        return password != null
                && password.length() >= 6
                && password.matches(".*[A-Za-z].*")
                && password.matches(".*\\d.*");
    }

    protected Dialog<ButtonType> createPasswordDialog(Window owner) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change Password");
        dialog.setHeaderText("Enter your current and new password.");
        dialog.initOwner(owner);
        return dialog;
    }

    protected VBox buildPasswordDialogContent(
            Region currentPwdBox,
            Region newPwdBox,
            Region confirmPwdBox,
            Label dialogMessage
    ) {
        VBox content = new VBox(
                12,
                new Label("Current Password"), currentPwdBox,
                new Label("New Password"), newPwdBox,
                new Label("Confirm Password"), confirmPwdBox,
                dialogMessage
        );
        content.setPadding(new Insets(20));
        content.setPrefWidth(360);
        return content;
    }

    protected void styleDialogButtons(Button updateButton, Button cancelButton) {
        String normal = """
            -fx-background-color: linear-gradient(to right, #16a34a, #22c55e);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-background-radius: 10;
            -fx-cursor: hand;
            -fx-padding: 8 18 8 18;
        """;

        String hover = """
            -fx-background-color: linear-gradient(to right, #15803d, #16a34a);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-background-radius: 10;
            -fx-cursor: hand;
            -fx-padding: 8 18 8 18;
            -fx-scale-x: 1.05;
            -fx-scale-y: 1.05;
        """;

        String cnormal = """
            -fx-background-color: linear-gradient(to right, #e5e7eb, #f3f4f6);
            -fx-text-fill: #111827;
            -fx-font-weight: bold;
            -fx-background-radius: 10;
            -fx-cursor: hand;
            -fx-padding: 8 18 8 18;
        """;

        String chover = """
            -fx-background-color: linear-gradient(to right, #d1d5db, #e5e7eb);
            -fx-text-fill: #111827;
            -fx-font-weight: bold;
            -fx-background-radius: 10;
            -fx-cursor: hand;
            -fx-padding: 8 18 8 18;
            -fx-scale-x: 1.05;
            -fx-scale-y: 1.05;
        """;

        updateButton.setStyle(normal);
        updateButton.setOnMouseEntered(e -> updateButton.setStyle(hover));
        updateButton.setOnMouseExited(e -> updateButton.setStyle(normal));

        cancelButton.setStyle(cnormal);
        cancelButton.setOnMouseEntered(e -> cancelButton.setStyle(chover));
        cancelButton.setOnMouseExited(e -> cancelButton.setStyle(cnormal));
    }

    private void stylePasswordInput(TextField field) {
        field.setPrefHeight(40);
        field.setStyle("""
            -fx-background-color: white;
            -fx-border-color: #d1d5db;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 0 12 0 12;
            -fx-font-size: 14px;
        """);
    }

    private Button createEyeButton(ImageView icon) {
        Button button = new Button();
        button.setGraphic(icon);
        button.setStyle("""
            -fx-background-color: transparent;-fx-cursor: hand;
            -fx-padding: 0 8 0 8;
        """);
        return button;
    }

    private ImageView createEyeIcon(Image image) {
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(20);
        imageView.setFitHeight(20);
        imageView.setPreserveRatio(true);
        return imageView;
    }

    private HBox createPasswordBox(
            PasswordField passwordField,
            TextField visibleField,
            Image eye,
            Image eyeOff,
            boolean[] shownState
    ) {
        passwordField.setVisible(true);
        passwordField.setManaged(true);

        visibleField.setVisible(false);
        visibleField.setManaged(false);

        stylePasswordInput(passwordField);
        stylePasswordInput(visibleField);

        ImageView eyeIcon = createEyeIcon(eye);
        Button eyeButton = createEyeButton(eyeIcon);

        eyeButton.setOnAction(e -> {
            shownState[0] = !shownState[0];

            if (shownState[0]) {
                visibleField.setText(passwordField.getText());
                visibleField.setVisible(true);
                visibleField.setManaged(true);

                passwordField.setVisible(false);
                passwordField.setManaged(false);

                eyeIcon.setImage(eyeOff);
            } else {
                passwordField.setText(visibleField.getText());
                passwordField.setVisible(true);
                passwordField.setManaged(true);

                visibleField.setVisible(false);
                visibleField.setManaged(false);

                eyeIcon.setImage(eye);
            }
        });

        StackPane stack = new StackPane(passwordField, visibleField);
        HBox.setHgrow(stack, Priority.ALWAYS);

        HBox box = new HBox(6, stack, eyeButton);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private String getPasswordText(PasswordField passwordField, TextField visibleField, boolean shown) {
        String text = shown ? visibleField.getText() : passwordField.getText();
        return text == null ? "" : text.trim();
    }

    @FunctionalInterface
    protected interface PasswordUpdater {
        boolean update(String hashedPassword);
    }

    @FunctionalInterface
    protected interface PasswordSuccessHandler {
        void onSuccess(String hashedPassword);
    }

    protected void openChangePasswordDialog(
            Window owner,
            Label lblMsg,
            String currentStoredPassword,
            PasswordUpdater updater,
            PasswordSuccessHandler successHandler
    ) {
        Dialog<ButtonType> dialog = createPasswordDialog(owner);

        ButtonType updateBtn = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(updateBtn, ButtonType.CANCEL);

        Image eye = new Image(getClass().getResourceAsStream("/image/eye.png"));
        Image eyeOff = new Image(getClass().getResourceAsStream("/image/eyeOff.png"));

        PasswordField currentPwd = new PasswordField();
        TextField currentVisible = new TextField();
        currentPwd.setPromptText("Current Password");
        currentVisible.setPromptText("Current Password");
        final boolean[] currentShown = {false};
        HBox currentBox = createPasswordBox(currentPwd, currentVisible, eye, eyeOff, currentShown);

        PasswordField newPwd = new PasswordField();
        TextField newVisible = new TextField();
        newPwd.setPromptText("New Password");
        newVisible.setPromptText("New Password");
        final boolean[] newShown = {false};
        HBox newBox = createPasswordBox(newPwd, newVisible, eye, eyeOff, newShown);

        PasswordField confirmPwd = new PasswordField();
        TextField confirmVisible = new TextField();
        confirmPwd.setPromptText("Confirm Password");
        confirmVisible.setPromptText("Confirm Password");
        final boolean[] confirmShown = {false};
        HBox confirmBox = createPasswordBox(confirmPwd, confirmVisible, eye, eyeOff, confirmShown);

        Label dialogMessage = new Label();
        dialogMessage.setStyle("-fx-text-fill:red;");

        VBox content = buildPasswordDialogContent(
                currentBox,
                newBox,
                confirmBox,
                dialogMessage
        );
        dialog.getDialogPane().setContent(content);

        Button updateButton = (Button) dialog.getDialogPane().lookupButton(updateBtn);
        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        styleDialogButtons(updateButton, cancelButton);

        updateButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String current = getPasswordText(currentPwd, currentVisible, currentShown[0]);
            String newPass = getPasswordText(newPwd, newVisible, newShown[0]);
            String confirm = getPasswordText(confirmPwd, confirmVisible, confirmShown[0]);

            if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                dialogMessage.setText("Please fill all password fields.");
                event.consume();
                return;
            }

            if (!isValidPassword(newPass)) {
                dialogMessage.setText("Password must be at least 6 characters and include letters and numbers.");
                event.consume();
                return;
            }

            if (!newPass.equals(confirm)) {
                dialogMessage.setText("New passwords do not match.");
                event.consume();
                return;
            }

            if (!PasswordUtil.verifyPassword(current, currentStoredPassword)) {
                dialogMessage.setText("Current password is incorrect.");
                event.consume();
                return;
            }

            try {
                String hashedPassword = PasswordUtil.hashPassword(newPass);
                boolean ok = updater.update(hashedPassword);

                if (ok) {
                    successHandler.onSuccess(hashedPassword);
                    showMessage(lblMsg, "Password updated successfully.", "green");
                } else {
                    showMessage(lblMsg, "Failed to update password.", "red");
                    event.consume();
                }
            } catch (Exception e) {
                e.printStackTrace();
                showMessage(lblMsg, "Error updating password.", "red");
                event.consume();
            }
        });

        dialog.showAndWait();
    }
}