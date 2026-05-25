package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.resultDAO;
import examModel.teacherPassRateRowModel;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class teacherPassRateController {

    @FXML
    private Label lblAvatar;
    @FXML private Label lblUser;
    @FXML private Label lblTotalExams;
    @FXML private Label lblAveragePassRate;
    @FXML private Label lblMessage;
    @FXML private FlowPane cardContainer;
    @FXML private TextField txtSearch;

    private final List<teacherPassRateRowModel> allRows = new ArrayList<>();
    private final resultDAO resultDao = new resultDAO();

    @FXML
    public void initialize() {
        String teacherName = TeacherSession.getTeacherName();
        lblUser.setText("Welcome " + teacherName);
        lblAvatar.setText(teacherNavController.getAvatarLetter(teacherName));

        if (txtSearch != null) {
            txtSearch.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        }

        loadPassRateCards();
    }

    private void loadPassRateCards() {
        try {
            int teacherId = TeacherSession.getTeacherId();
            List<teacherPassRateRowModel> list = resultDao.getPassRateByExamForTeacher(teacherId);

            allRows.clear();
            cardContainer.getChildren().clear();

            if (list == null || list.isEmpty()) {
                lblTotalExams.setText("0");
                lblAveragePassRate.setText("0%");
                lblMessage.setText("No exam result data found.");
                return;
            }

            allRows.addAll(list);

            lblTotalExams.setText(String.valueOf(list.size()));

            double overallPassRate = resultDao.getPassRateByTeacher(teacherId);
            lblAveragePassRate.setText(String.format("%.1f%%", overallPassRate));

            applyFilter();

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error loading pass rate.");
        }
    }

    private void applyFilter() {
        String keyword = txtSearch == null || txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

        cardContainer.getChildren().clear();

        int matchedCount = 0;

        for (teacherPassRateRowModel row : allRows) {
            if (matchesSearch(row, keyword)) {
                cardContainer.getChildren().add(createExamCard(row));
                matchedCount++;
            }
        }

        if (matchedCount == 0) {
            lblMessage.setText(keyword.isBlank()
                    ? "No exam result data found."
                    : "No exams match your search.");
        } else {
            lblMessage.setText("");
        }
    }

    private boolean matchesSearch(teacherPassRateRowModel row, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String examTitle = safe(row.getExamTitle()).toLowerCase();
        String subject = safe(row.getSubject()).toLowerCase();
        String department = safe(row.getDepartment()).toLowerCase();
        String year = myExamsController.formatYear(row.getYear()).toLowerCase();
        String statusText = getStatusText(row.getPassRate()).toLowerCase();

        return examTitle.contains(keyword) || subject.contains(keyword)
                || department.contains(keyword) || year.contains(keyword)
                || statusText.contains(keyword);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }


    private VBox createExamCard(teacherPassRateRowModel row) {VBox card = new VBox(10);
        card.getStyleClass().add("exam-card");

        Label lblTitle = new Label(row.getExamTitle());
        lblTitle.getStyleClass().add("exam-title");
        lblTitle.setWrapText(true);

        Label lblDepartment = new Label("Department: " + row.getDepartment());
        lblDepartment.getStyleClass().add("exam-info");

        Label lblSubject = new Label("Subject: " + row.getSubject());
        lblSubject.getStyleClass().add("exam-info");

        Label lblYear = new Label("Year: " + myExamsController.formatYear(row.getYear()));
        lblYear.getStyleClass().add("exam-info");

        Label lblStudents = new Label("Students: " + row.getTotalStudents());
        lblStudents.getStyleClass().add("exam-info");

        Region spacer = new Region();
        VBox.setVgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        //students don't answer yet
        if (row.getTotalStudents() == 0) {
            Label lblNoResult = new Label("📝 Waiting for students to take exam");
            lblNoResult.getStyleClass().add("no-result");

            card.getChildren().addAll(
                    lblTitle,
                    lblDepartment,
                    lblSubject,
                    lblYear,
                    lblStudents,
                    spacer,
                    lblNoResult
            );
        } else {
            Label lblRateText = new Label("Pass Rate");
            lblRateText.getStyleClass().add("rate-label");

            Label lblRate = new Label(String.format("%.1f%%", row.getPassRate()));

            if (row.getPassRate() >= 80) {
                lblRate.getStyleClass().add("rate-value-good");
            } else if (row.getPassRate() >= 60) {
                lblRate.getStyleClass().add("rate-value-mid");
            } else {
                lblRate.getStyleClass().add("rate-value-low");
            }

            Label lblStatus = new Label(getStatusText(row.getPassRate()));
            lblStatus.getStyleClass().add(getStatusStyle(row.getPassRate()));

            card.getChildren().addAll(
                    lblTitle,
                    lblDepartment,
                    lblSubject,
                    lblYear,
                    lblStudents,
                    spacer,
                    lblRateText,
                    lblRate,
                    lblStatus
            );
        }

        return card;
    }

    private String getStatusText(double rate) {
        if (rate >= 80) return "Excellent Performance";
        if (rate >= 60) return "Moderate Performance";
        return "Needs Improvement";
    }

    private String getStatusStyle(double rate) {
        if (rate >= 80) return "pill-good";
        if (rate >= 60) return "pill-mid";
        return "pill-low";
    }

    @FXML
    public void onRefresh() {
        if (txtSearch != null) {
            txtSearch.clear();
        }
        loadPassRateCards();
    }

    @FXML
    public void onDashboard(ActionEvent e) {
        switchscene.change(e, "teacher_dashboard.fxml");
    }

    @FXML
    public void onLogout(ActionEvent e) {
        switchscene.change(e, "home.fxml");
    }

    @FXML
    public void onViewChart(ActionEvent event) {
        switchscene.change(event, "teacher_pass_rate_chart.fxml");
    }
}