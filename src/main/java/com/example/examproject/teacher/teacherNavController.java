package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class teacherNavController {

    @FXML
    private Label lblTeacherName;

    @FXML
    private Label lblAvatar;

    @FXML
    public void initialize() {
        String teacherName = TeacherSession.getTeacherName();
        lblTeacherName.setText("Welcome " + teacherName);
        lblAvatar.setText(getAvatarLetter(teacherName));
    }

    public static String getAvatarLetter(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "T";
        }

        //get letter after U/Daw
        String[] parts = name.trim().split("\\s+");

        if (parts.length >= 2) {
            return parts[1].substring(0, 1).toUpperCase();
        }

        return parts[0].substring(0, 1).toUpperCase();
    }

    @FXML
    public void onDashboard(ActionEvent e) {
        switchscene.change(e, "teacher_dashboard.fxml");
    }

    @FXML
    public void onCreateExam(ActionEvent e) {
        switchscene.change(e, "create_exam.fxml");
    }

    @FXML
    public void onViewExam(ActionEvent e) {
        switchscene.change(e, "create_question.fxml");
    }

    @FXML
    public void onStudentResults(ActionEvent e) {
        switchscene.change(e, "teacher_result.fxml");
    }

    @FXML
    public void onProfile(ActionEvent e) {
        switchscene.change(e,"teacher_profile.fxml");
    }
    @FXML
    public void onLogout(ActionEvent e) {
        TeacherSession.clear();
        switchscene.change(e, "home.fxml");
    }

}