package com.example.examproject.student;

import examModel.examRowModel;

import java.util.List;

public class completedExamsController extends BaseStudentExamController {

    @Override
    protected List<examRowModel> fetchExams(int studentId) {
        return dao.getCompletedExamsByStudent(studentId);
    }

    @Override
    protected String getBadgeText() {
        return "Completed";
    }

    @Override
    protected String getBadgeStyleClass() {
        return "badge-completed";
    }

    @Override
    protected String getCardStyleClass() {
        return "completed-card";
    }

    @Override
    protected String getNoteText() {
        return "You have already answered this exam.";
    }

    @Override
    protected String getNoteStyleClass() {
        return "completed-note";
    }

    @Override
    protected String getEmptyTitle() {
        return "No Completed Exams";
    }

    @Override
    protected String getEmptyMessage() {
        return "You have not completed any exams yet.";
    }

    @Override
    protected String getNoMatchMessage() {
        return "No completed exams match your search.";
    }

    @Override
    protected boolean shouldIncludeDepartmentInSearch() {
        return true;
    }
}