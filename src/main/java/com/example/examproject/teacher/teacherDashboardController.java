package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.examDAO;
import examDAO.studentDAO;
import examDAO.resultDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;

public class teacherDashboardController {

    @FXML private Label lblTotalExams;
    @FXML private Label lblStudentsAppeared;
    @FXML private Label lblPassRate;

    private final examDAO examDAO = new examDAO();
    private final studentDAO studentDAO = new studentDAO();
    private final resultDAO resultDAO = new resultDAO();

    @FXML
    public void initialize() throws Exception {
        loadCards();
    }

    public void loadCards() throws Exception {
        int teacherId = TeacherSession.getTeacherId();

        int totalSubmit = examDAO.countSubmittedExams(teacherId);
        lblTotalExams.setText(String.valueOf(totalSubmit));

        int totalStudentsAppeared = studentDAO.getTotalStudentsByTeacherSubject(teacherId);
        lblStudentsAppeared.setText(String.valueOf(totalStudentsAppeared));

        double passRate = resultDAO.getPassRateByTeacher(teacherId);
        lblPassRate.setText(String.format("%.1f%%", passRate));

    }

    @FXML
    public void viewExam(MouseEvent e) {
        switchscene.changeMouse(e, "my_exams.fxml");
    }


    public void viewStudent(MouseEvent mouseEvent) {
        switchscene.changeMouse(mouseEvent,"students_appeared.fxml");
    }

    public void viewPassRate(MouseEvent mouseEvent) {
        switchscene.changeMouse(mouseEvent,"teacher_pass_rate.fxml");
    }
}