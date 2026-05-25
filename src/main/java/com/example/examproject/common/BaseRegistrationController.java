package com.example.examproject.common;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

import java.net.URL;
import java.util.ResourceBundle;

public abstract class BaseRegistrationController implements Initializable {

    @FXML
    protected TextField txtEmail;

    @FXML
    protected PasswordField passwordField;

    @FXML
    protected TextField txtPassword;

    @FXML
    protected ImageView eyeIcon;

    @FXML
    protected Text lblMessage;

    protected boolean passwordVisible = false;
    protected Image eye;
    protected Image eyeOff;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        eye = new Image(getClass().getResourceAsStream("/image/eye.png"));
        eyeOff = new Image(getClass().getResourceAsStream("/image/eyeOff.png"));

        eyeIcon.setImage(eye);

        txtPassword.setVisible(false);
        txtPassword.setManaged(false);

        passwordField.setVisible(true);
        passwordField.setManaged(true);

        lblMessage.setText("");

        initializeData();
    }

    protected abstract void initializeData();

    protected String getCurrentPassword() {
        return passwordVisible ? txtPassword.getText() : passwordField.getText();
    }

    protected void showError(String message) {
        lblMessage.setText(message);
        lblMessage.setStyle("-fx-text-fill:red;");
    }

    protected void showSuccess(String message) {
        lblMessage.setText(message);
        lblMessage.setStyle("-fx-text-fill:green;");
    }

    protected void clearMessage() {
        lblMessage.setText("");
    }

    protected boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@gmail\\.com$");
    }

    protected boolean isValidPassword(String password) {
        return password != null && password.matches("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");
    }

    @FXML
    protected void onTogglePassword() {
        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            txtPassword.setText(passwordField.getText());
            txtPassword.setVisible(true);
            txtPassword.setManaged(true);

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            eyeIcon.setImage(eyeOff);
        } else {
            passwordField.setText(txtPassword.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            txtPassword.setVisible(false);
            txtPassword.setManaged(false);

            eyeIcon.setImage(eye);
        }
    }

    protected void clearPasswordFields() {
        txtPassword.clear();
        passwordField.clear();

        passwordVisible = false;

        txtPassword.setVisible(false);
        txtPassword.setManaged(false);

        passwordField.setVisible(true);
        passwordField.setManaged(true);

        eyeIcon.setImage(eye);
    }
}