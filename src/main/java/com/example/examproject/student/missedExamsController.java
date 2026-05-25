package com.example.examproject.student;

import examModel.examRowModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.util.List;

public class missedExamsController extends BaseStudentExamController {

    @FXML private Label lblNoExam;

    @Override
    protected List<examRowModel> fetchExams(int studentId) {
        return dao.getMissedExams(studentId);
    }

    @Override
    protected String getBadgeText() {
        return "Missed";
    }

    @Override
    protected String getBadgeStyleClass() {
        return "badge-missed";
    }

    @Override
    protected String getCardStyleClass() {
        return "missed-card";
    }

    @Override
    protected String getNoteText() {
        return "You did not answer this exam before time expired.";
    }

    @Override
    protected String getNoteStyleClass() {
        return "missed-note";
    }

    @Override
    protected String getEmptyTitle() {
        return "No Missed Exams";
    }

    @Override
    protected String getEmptyMessage() {
        return "You do not have any missed exams.";
    }

    @Override
    protected String getNoMatchMessage() {
        return "No missed exams match your search.";
    }

    @Override
    protected boolean shouldIncludeDepartmentInSearch() {
        return false;
    }

    @Override
    protected void showEmptyState() {
        super.showEmptyState();

        if (lblNoExam != null) {
            lblNoExam.setText("No missed exams.");
            lblNoExam.setVisible(false);
            lblNoExam.setManaged(false);
        }
    }
}