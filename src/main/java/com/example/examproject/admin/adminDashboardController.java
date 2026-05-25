package com.example.examproject.admin;

import com.example.examproject.switchscene;
import examDAO.*;
import javafx.fxml.FXML;
import javafx.scene.input.MouseEvent;

import javafx.scene.control.Label;

public class adminDashboardController {

    @FXML private Label lblTotalTeachers;
    @FXML private Label lblTotalStudents;
    @FXML private Label lblTotalExams;
    @FXML private Label lblPendingTeachers;
    @FXML private Label lblPendingStudents;

    private teacherDAO teacherDAO = new teacherDAO();
    private studentDAO studentDAO = new studentDAO();
    private studentRegDAO studentRegDAO = new studentRegDAO();
    private teacherRegDAO teacherRegDAO = new teacherRegDAO();
    private examDAO examDAO = new examDAO();

    @FXML
    public void initialize() {
        teacherCounts();
        studentCounts();
        pendingTeacherCounts();
        pendingStudentCounts();
        examCounts();
    }

    //to show teacher count on card
    private void teacherCounts() {
        int totalTeachers = teacherDAO.getTotalTeachers();
        lblTotalTeachers.setText(String.valueOf(totalTeachers));
    }

    //show teacher list
    public void teacherList(javafx.scene.input.MouseEvent mouseEvent) {
        switchscene.changeMouse(mouseEvent,"teacher_list.fxml");
    }

    //to show student count on card
    private void studentCounts() {
        int totalStudents = studentDAO.getTotalStudents();
        lblTotalStudents.setText(String.valueOf(totalStudents));
    }

    public void studentList(javafx.scene.input.MouseEvent mouseEvent) {
        switchscene.changeMouse(mouseEvent,"student_list.fxml");
    }

    private void pendingStudentCounts() {
        int students = studentRegDAO.getTotalPendingStudents();
        lblPendingStudents.setText(String.valueOf(students));
    }

    @FXML
    void pendingStudent(javafx.scene.input.MouseEvent event) {
        switchscene.changeMouse(event,"view_students.fxml");

    }

    private void pendingTeacherCounts() {
        int teachers = teacherRegDAO.getTotalPendingTeachers();
        lblPendingTeachers.setText(String.valueOf(teachers));
    }

    @FXML
    void pendingTeacher(MouseEvent event) {
        switchscene.changeMouse(event,"view_teachers.fxml");

    }

    private void examCounts() {
        int totalExam = examDAO.getTotalExam();
        lblTotalExams.setText(String.valueOf(totalExam));
    }

    @FXML
    public void examList(MouseEvent mouseEvent) {
        switchscene.changeMouse(mouseEvent,"exam_list.fxml");
    }
}