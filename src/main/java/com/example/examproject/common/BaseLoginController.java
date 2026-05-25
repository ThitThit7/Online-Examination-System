package com.example.examproject.common;

import com.example.examproject.DBConnection;
import com.example.examproject.PasswordUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public abstract class BaseLoginController implements Initializable {

    @FXML
    protected TextField emailField;

    @FXML
    protected PasswordField passwordField;

    @FXML
    protected ImageView eyeIcon;

    @FXML
    protected TextField txtPasswordVisible;

    @FXML
    protected Text lblError;

    protected boolean passwordVisible = false;
    protected Image eye;
    protected Image eyeOff;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        eye = new Image(getClass().getResourceAsStream("/image/eye.png"));
        eyeOff = new Image(getClass().getResourceAsStream("/image/eyeOff.png"));

        eyeIcon.setImage(eye);

        txtPasswordVisible.setVisible(false);
        txtPasswordVisible.setManaged(false);

        clearError();
    }

    protected String getCurrentPassword() {
        return passwordVisible ? txtPasswordVisible.getText() : passwordField.getText();
    }

    protected void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    protected void clearError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    protected boolean isValidGmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9._%+-]+@gmail\\.com$");
    }

    protected boolean isValidPassword(String password) {
        return password != null && password.matches("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");
    }

    @FXML
    protected void onTogglePassword() {
        passwordVisible = !passwordVisible;

        if (passwordVisible) {
            txtPasswordVisible.setText(passwordField.getText());
            txtPasswordVisible.setVisible(true);
            txtPasswordVisible.setManaged(true);

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            eyeIcon.setImage(eyeOff);
        } else {
            passwordField.setText(txtPasswordVisible.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);

            txtPasswordVisible.setVisible(false);
            txtPasswordVisible.setManaged(false);

            eyeIcon.setImage(eye);
        }
    }

    @FXML
    public void onLogin(ActionEvent event) {
        clearError();

        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String inputPassword = getCurrentPassword() == null ? "" : getCurrentPassword().trim();

        if (email.isEmpty() || inputPassword.isEmpty()) {
            showError("Please enter email and password!");
            return;
        }

        if (!isValidGmail(email)) {
            showError("Email must be a valid @gmail.com address.");
            return;
        }

        if (!isValidPassword(inputPassword)) {
            showError("Password must be at least 6 characters and include letters and numbers.");
            return;
        }

        String sql = "SELECT * FROM " + getTableName()
                + " WHERE email=? AND status='ACTIVE' LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    showError("Invalid email or password!");
                    return;
                }

                String storedPassword = rs.getString("password");

                if (!PasswordUtil.verifyPassword(inputPassword, storedPassword)) {
                    showError("Invalid email or password!");
                    return;
                }

                handleLoginSuccess(rs, event);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showError("Error connecting to database!");
        }
    }

    protected abstract void handleLoginSuccess(ResultSet rs, ActionEvent event) throws Exception;

    protected abstract String getTableName();
}