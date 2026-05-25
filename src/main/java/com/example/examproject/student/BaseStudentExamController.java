package com.example.examproject.student;

import com.example.examproject.DateUtil;
import examDAO.examDAO;
import examModel.examRowModel;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseStudentExamController {

    @FXML protected FlowPane examContainer;
    @FXML protected TextField txtSearch;
    @FXML protected Label lblCount;

    protected final examDAO dao = new examDAO();
    protected final List<examRowModel> exams = new ArrayList<>();
    protected final List<examRowModel> filteredExams = new ArrayList<>();

    @FXML
    public void initialize() {
        loadExams();

        if (txtSearch != null) {
            txtSearch.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        }
    }

    protected void loadExams() {
        examContainer.getChildren().clear();
        exams.clear();
        filteredExams.clear();

        if (!StudentSession.isStudentLogin()) {
            showEmptyState();
            return;
        }

        int studentId = StudentSession.getStudentId();
        List<examRowModel> list = fetchExams(studentId);

        if (list == null || list.isEmpty()) {
            showEmptyState();
            return;
        }

        exams.addAll(list);
        applyFilter();
    }

    protected void applyFilter() {
        filteredExams.clear();

        String keyword = txtSearch == null || txtSearch.getText() == null
                ? ""
                : txtSearch.getText().trim().toLowerCase();

        for (examRowModel exam : exams) {
            if (matchesSearch(exam, keyword)) {
                filteredExams.add(exam);
            }
        }

        renderExams();
    }

    protected boolean matchesSearch(examRowModel exam, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String title = safe(exam.getTitle()).toLowerCase();
        String subject = safe(exam.getSubject()).toLowerCase();
        String department = shouldIncludeDepartmentInSearch()
                ? safe(exam.getDepartment()).toLowerCase()
                : "";
        String year = DateUtil.formatYear(exam.getYear()).toLowerCase();
        String date = formatDate(exam).toLowerCase();

        return title.contains(keyword)
                || subject.contains(keyword)
                || department.contains(keyword)
                || year.contains(keyword)
                || date.contains(keyword);
    }

    protected void renderExams() {
        examContainer.getChildren().clear();

        int count = 0;
        for (examRowModel exam : filteredExams) {
            examContainer.getChildren().add(createExamCard(exam));
            count++;
        }

        if (lblCount != null) {
            lblCount.setText(String.valueOf(count));
        }

        if (count == 0) {
            String keyword = txtSearch == null || txtSearch.getText() == null
                    ? ""
                    : txtSearch.getText().trim();

            examContainer.getChildren().add(
                    studentDashboardController.createEmptyCard(
                            getEmptyTitle(),
                            keyword.isBlank() ? getEmptyMessage() : getNoMatchMessage(),
                            false
                    )
            );
        }
    }

    protected VBox createExamCard(examRowModel exam) {
        VBox card = new VBox(12);
        card.getStyleClass().addAll("exam-card", getCardStyleClass());
        card.setPrefWidth(340);
        card.setPadding(new Insets(18));

        Label title = new Label(exam.getTitle());
        title.getStyleClass().add("exam-title");
        title.setWrapText(true);
        Label badge = new Label(getBadgeText());
        badge.getStyleClass().add(getBadgeStyleClass());

        HBox header = new HBox(10, title);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(spacer, badge);

        Label note = new Label(getNoteText());
        note.getStyleClass().add(getNoteStyleClass());
        note.setWrapText(true);

        VBox info = new VBox(8);
        info.getChildren().addAll(
                createInfoRow("Department", exam.getDepartment()),
                createInfoRow("Subject", exam.getSubject()),
                createInfoRow("Year", DateUtil.formatYear(exam.getYear())),
                createInfoRow("Date", formatDate(exam)),
                createInfoRow("Duration", exam.getDuration() + (exam.getDuration() == 1 ? " min" : " mins"))
        );

        card.getChildren().addAll(header, note, info);
        return card;
    }

    protected void showEmptyState() {
        examContainer.getChildren().clear();

        if (lblCount != null) {
            lblCount.setText("0");
        }

        examContainer.getChildren().add(
                studentDashboardController.createEmptyCard(getEmptyTitle(), getEmptyMessage(),false)
        );
    }

    protected String safe(String value) {
        return value == null ? "" : value;
    }

    public static String formatDate(examRowModel exam) {
        if (exam == null || exam.getDate() == null) {
            return "-";
        }

        LocalDate localDate = exam.getDate().toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return localDate.format(formatter);
    }

    public static HBox createInfoRow(String key, String value) {
        Label lblKey = new Label(key + ":");
        lblKey.getStyleClass().add("exam-key");

        Label lblValue = new Label(value == null ? "-" : value);
        lblValue.getStyleClass().add("exam-val");
        lblValue.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        return new HBox(10, lblKey, spacer, lblValue);
    }

    @FXML
    protected void onRefresh() {
        if (txtSearch != null) {
            txtSearch.clear();
        }
        loadExams();
    }

    protected abstract List<examRowModel> fetchExams(int studentId);

    protected abstract String getBadgeText();

    protected abstract String getBadgeStyleClass();

    protected abstract String getCardStyleClass();

    protected abstract String getNoteText();

    protected abstract String getNoteStyleClass();

    protected abstract String getEmptyTitle();

    protected abstract String getEmptyMessage();

    protected abstract String getNoMatchMessage();

    protected boolean shouldIncludeDepartmentInSearch() {
        return true;
    }
}