package com.example.examproject.student;

import com.example.examproject.switchscene;
import com.example.examproject.teacher.TeacherSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class studentNavController {

    @FXML
    private Label lblStudentName;

    @FXML
    private Label lblAvatar;

    @FXML
    public void initialize() {
        String name = StudentSession.getStudentName();
        lblStudentName.setText("Welcome " + name);
        lblAvatar.setText(getAvatar(name));

    }

    public static String getAvatar(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "S";
        }
        return name.trim().substring(0, 1).toUpperCase();
    }

    @FXML
    public void onDashboard(ActionEvent e) {
        switchscene.change(e, "student_dashboard.fxml");
    }

    @FXML
    public void onProfile(ActionEvent e) {
        switchscene.change(e, "student_profile.fxml");
    }

    @FXML
    public void onResults(ActionEvent e) {
        switchscene.change(e, "student_result.fxml");
    }

    @FXML
    public void onLogout(ActionEvent e) {
        StudentSession.clear();
        switchscene.change(e, "home.fxml");
    }
}