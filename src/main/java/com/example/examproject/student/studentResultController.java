package com.example.examproject.student;

import com.example.examproject.switchscene;
import examDAO.resultDAO;
import examModel.studentResultRow;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class studentResultController {

    @FXML private Label lblStatus;
    @FXML private Label lblTotal;
    @FXML private Label lblAverage;
    @FXML private Label lblHighest;
    @FXML private Label lblOverview;
    @FXML private Label lblSelectedExam;
    @FXML private Label lblSelectedSubject;
    @FXML private Label lblSelectedDate;
    @FXML private Label lblSelectedScore;
    @FXML private Label lblSelectedPercent;
    @FXML private Label lblSelectedGrade;
    @FXML private Label lblProgress;
    @FXML private Label lblSelectHint;

    @FXML private ProgressBar progressSelected;
    @FXML private ProgressBar progressAverage;
    @FXML private PieChart pieChart;
    @FXML private FlowPane cardContainer;
    @FXML private VBox overviewPane;
    @FXML private TextField txtSearch;

    private final SimpleDateFormat fmt = new SimpleDateFormat("dd-MM-yyyy");
    private final List<studentResultRow> allRows = new ArrayList<>();
    private final resultDAO dao = new resultDAO();

    @FXML
    public void initialize() {
        pieChart.setClockwise(true);
        pieChart.setLabelsVisible(true);
        pieChart.setStartAngle(90);

        if (txtSearch != null) {
            txtSearch.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        }

        loadData();
    }

    private void clearSelectedDetails() {
        if (overviewPane != null) {
            overviewPane.setVisible(false);
            overviewPane.setManaged(false);
        }

        if (lblSelectHint != null) {
            lblSelectHint.setVisible(true);
            lblSelectHint.setManaged(true);
        }
    }

    private boolean isValidRow(studentResultRow row) {
        return row != null
                && row.getFullMark() > 0
                && row.getMark() >= 0
                && row.getMark() <= row.getFullMark();
    }

    //percent
    private double getSafePercentage(studentResultRow row) {
        if (!isValidRow(row)) {
            return 0;
        }else return (row.getMark() * 100.0) / row.getFullMark();
    }

    //progress
    private double getSafeProgress(studentResultRow row) {
        if (!isValidRow(row)) {
            return 0;
        }else return (double) row.getMark() / row.getFullMark();
    }

    //exam by exam result
    private void showResultDetails(studentResultRow row) {
        String dateText = row.getDate() != null ? fmt.format(row.getDate()) : "-";
        String grade = getGradeCategory(row);

        lblOverview.setText("");
        lblSelectedExam.setText("Exam: " + safe(row.getExamTitle()));
        lblSelectedSubject.setText("Subject: " + safe(row.getSubject()));
        lblSelectedDate.setText("Date: " + dateText);
        lblSelectedScore.setText("Score: " + row.getMark() + "/" + row.getFullMark());

        if (isValidRow(row)) {
            double percent = getSafePercentage(row);
            lblSelectedPercent.setText(String.format("Percentage: %.1f%%", percent));
            lblProgress.setText("Progress:");
            progressSelected.setProgress(getSafeProgress(row));
        } else {
            lblSelectedPercent.setText("Percentage: Invalid");
            lblProgress.setText("Progress: Invalid");
            progressSelected.setProgress(0);
        }

        lblSelectedGrade.setText("Grade: " + grade);

        renderSelectedExamPieChart(row);

        if (overviewPane != null) {
            overviewPane.setVisible(true);
            overviewPane.setManaged(true);
        }

        if (lblSelectHint != null) {
            lblSelectHint.setVisible(false);
            lblSelectHint.setManaged(false);
        }

        progressAverage.setPrefWidth(300);
        progressAverage.setMinHeight(18);
        progressAverage.setPrefHeight(18);
        progressAverage.setMaxHeight(18);

        progressSelected.setPrefWidth(150);
        progressSelected.setMaxWidth(150);
        progressSelected.setMinWidth(150);
        progressSelected.setMinHeight(12);
        progressSelected.setPrefHeight(12);
        progressSelected.setMaxHeight(12);

        overviewPane.requestLayout();
    }

    private void loadData() {
        int studentId = StudentSession.getStudentId();

        try {
            List<studentResultRow> rows = dao.getResultsByStudent(studentId);

            allRows.clear();
            if (rows != null) {
                allRows.addAll(rows);
            }

            // overall summary + overall pie chart
            renderSummary(allRows);
            renderPieChart(allRows);

            applyFilter();

        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Failed to load results.");
        }
    }

    //search
    private void applyFilter() {
        String keyword = txtSearch == null || txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

        List<studentResultRow> filtered = new ArrayList<>();

        for (studentResultRow row : allRows) {
            if (matchesSearch(row, keyword)) {
                filtered.add(row);
            }
        }

        renderCards(filtered);

        clearSelectedDetails();
        lblOverview.setText("Grade Overview");

        if (filtered.isEmpty()) {
            lblStatus.setText(keyword.isBlank() ? "No results found." : "No results match your search.");
        } else {
            lblStatus.setText("");
        }
    }

    private boolean matchesSearch(studentResultRow row, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String examTitle = safe(row.getExamTitle()).toLowerCase();
        String subject = safe(row.getSubject()).toLowerCase();
        String grade = getGradeCategory(row).toLowerCase();
        String date = row.getDate() != null ? fmt.format(row.getDate()).toLowerCase() : "-";

        return examTitle.contains(keyword) || subject.contains(keyword)
                || grade.contains(keyword) || date.contains(keyword);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private void renderSummary(List<studentResultRow> rows) {
        int total = rows.size();
        double avgPercent = 0;
        int validCount = 0;

        int highestMark = 0;
        int highestFullMark = 0;

        for (studentResultRow row : rows) {
            if (isValidRow(row)) {
                double p = getSafePercentage(row); //overall average mark
                avgPercent += p;
                validCount++;

                if (row.getMark() > highestMark) { //overall highest mark
                    highestMark = row.getMark();
                    highestFullMark = row.getFullMark();
                }
            }
        }

        if (validCount > 0) {
            avgPercent = avgPercent / validCount;
        }

        lblTotal.setText(String.valueOf(total));
        lblAverage.setText(validCount > 0 ? String.format("%.1f%%", avgPercent) : "-");
        lblHighest.setText(highestFullMark > 0 ? highestMark + "/" + highestFullMark : "-");
        progressAverage.setProgress(validCount > 0 ? avgPercent / 100.0 : 0);
    }

    //grade
    private String getGradeCategory(studentResultRow row) {
        int mark = row.getMark();
        int fullMark = row.getFullMark();

        if (fullMark <= 0) {
            return "Invalid";
        }

        if (mark < 0 || mark > fullMark) {
            return "Invalid";
        }

        double excellentLine = fullMark * 4.0 / 5.0;
        double goodLine = fullMark * 3.5 / 5.0;
        double passLine = fullMark * 2.0 / 5.0;

        if (mark >= excellentLine) {
            return "Excellent";
        } else if (mark >= goodLine) {
            return "Good";
        } else if (mark >= passLine) {
            return "Pass";
        } else {
            return "Fail";
        }
    }

    private void applyGradePieColors() {
        pieChart.applyCss();
        pieChart.layout();

        for (PieChart.Data data : pieChart.getData()) {
            if (data.getNode() == null) continue;

            String name = data.getName();
            String color = "";

            switch (name) {
                case "Excellent":
                    color = "#16a34a";
                    break;
                case "Good":
                    color = "#2563eb";
                    break;
                case "Pass":
                    color = "#f59e0b";
                    break;
                case "Fail":
                    color = "#ef4444";
                    break;
                case "correct":
                    color = "#16a34a";
                    break;
                case "wrong":
                    color = "#ef4444";
                    break;
                case "Invalid":
                    color = "#ef4444";
                    break;
            }

            if (!color.isBlank()) {
                data.getNode().setStyle("-fx-pie-color: " + color + ";");
            }
        }

        // color symbol
        Platform.runLater(() -> {
            Set<Node> items = pieChart.lookupAll(".chart-legend-item");

            for (Node item : items) {
                if (!(item instanceof Label)) continue;

                Label legendItem = (Label) item;
                String text = legendItem.getText();

                Node symbol = legendItem.lookup(".chart-legend-item-symbol");
                if (symbol == null) continue;

                switch (text) {
                    case "Excellent":
                        symbol.setStyle("-fx-background-color: #16a34a, #16a34a;");
                        break;
                    case "Good":
                        symbol.setStyle("-fx-background-color: #2563eb, #2563eb;");
                        break;
                    case "Pass":
                        symbol.setStyle("-fx-background-color: #f59e0b, #f59e0b;");
                        break;
                    case "Fail":
                        symbol.setStyle("-fx-background-color: #ef4444, #ef4444;");
                        break;
                    case "correct":
                        symbol.setStyle("-fx-background-color: #16a34a, #16a34a;");
                        break;
                    case "wrong":
                        symbol.setStyle("-fx-background-color: #ef4444, #ef4444;");
                        break;
                    case "Invalid":
                        symbol.setStyle("-fx-background-color: #ef4444, #ef4444;");
                        break;
                }
            }
        });
    }

    //overall pie chart
    private void renderPieChart(List<studentResultRow> rows) {
        pieChart.getData().clear();

        int excellent = 0;
        int good = 0;
        int pass = 0;
        int fail = 0;

        for (studentResultRow row : rows) {
            String category = getGradeCategory(row);

            switch (category) {
                case "Excellent":
                    excellent++;
                    break;
                case "Good":
                    good++;
                    break;
                case "Pass":
                    pass++;
                    break;
                case "Fail":
                    fail++;
                    break;
            }
        }

        if (excellent > 0) {
            pieChart.getData().add(new PieChart.Data("Excellent", excellent));
        }
        if (good > 0) {
            pieChart.getData().add(new PieChart.Data("Good", good));
        }
        if (pass > 0) {
            pieChart.getData().add(new PieChart.Data("Pass", pass));
        }
        if (fail > 0) {
            pieChart.getData().add(new PieChart.Data("Fail", fail));
        }
        applyGradePieColors();
    }

    //pie chart by each exam
    private void renderSelectedExamPieChart(studentResultRow row) {
        pieChart.getData().clear();

        if (!isValidRow(row)) {
            PieChart.Data invalid = new PieChart.Data("Invalid", 1);
            pieChart.getData().add(invalid);

            pieChart.applyCss();
            pieChart.layout();

            if (invalid.getNode() != null) {
                invalid.getNode().setStyle("-fx-pie-color: #c62828;");
            }
            return;
        }

        int scored = row.getMark();
        int remaining = row.getFullMark() - row.getMark();

        PieChart.Data scoredData = null;
        PieChart.Data remainingData = null;

        //correct part
        if (scored > 0) {
            scoredData = new PieChart.Data("correct", scored);
            pieChart.getData().add(scoredData);
        }

        //wrong part
        if (remaining > 0) {
            remainingData = new PieChart.Data("wrong", remaining);
            pieChart.getData().add(remainingData);
        }


        applyGradePieColors();

        pieChart.applyCss();
        pieChart.layout();

        if (scoredData != null && scoredData.getNode() != null) {
            scoredData.getNode().setStyle("-fx-pie-color: #43a047;");
        }

        if (remainingData != null && remainingData.getNode() != null) {
            remainingData.getNode().setStyle("-fx-pie-color: #c62828;");
        }
    }

    private void renderCards(List<studentResultRow> rows) {
        cardContainer.getChildren().clear();

        if (rows == null || rows.isEmpty()) {
            VBox emptyCard = new VBox();
            emptyCard.getStyleClass().add("result-card");
            emptyCard.setPadding(new Insets(18));

            Label noData = new Label("No results found.");
            noData.getStyleClass().add("card-title");

            emptyCard.getChildren().add(noData);
            cardContainer.getChildren().add(emptyCard);
            return;
        }

        for (studentResultRow row : rows) {
            cardContainer.getChildren().add(createResultCard(row));
        }
    }

    private VBox createResultCard(studentResultRow row) {
        VBox card = new VBox(10);
        card.getStyleClass().add("result-card");
        card.setPrefWidth(240);
        card.setPadding(new Insets(16));

        Label examTitle = new Label(row.getExamTitle());
        examTitle.getStyleClass().add("card-title");
        examTitle.setWrapText(true);

        Label subject = new Label("Subject: " + safe(row.getSubject()));
        subject.getStyleClass().add("card-text");

        Date d = row.getDate();
        Label date = new Label("Date: " + (d != null ? fmt.format(d) : "-"));
        date.getStyleClass().add("card-text");

        String grade = getGradeCategory(row);
        Label gradeLabel = new Label(grade);

        //pill grade
        switch (grade) {
            case "Excellent":
                gradeLabel.getStyleClass().add("grade-excellent");
                break;
            case "Good":
                gradeLabel.getStyleClass().add("grade-good");
                break;
            case "Pass":
                gradeLabel.getStyleClass().add("grade-pass");
                break;
            case "Fail":
                gradeLabel.getStyleClass().add("grade-fail");
                break;
            default:
                gradeLabel.getStyleClass().add("grade-badge");
        }

        Button detailBtn = new Button("View");
        detailBtn.getStyleClass().add("view-btn");
        detailBtn.setOnAction(e -> showResultDetails(row));

        card.getChildren().addAll(examTitle, subject, date, gradeLabel, detailBtn);

        return card;
    }


    public void onDashboard(ActionEvent actionEvent) {
        switchscene.change(actionEvent, "student_dashboard.fxml");
    }

    public void onLogout(ActionEvent actionEvent) {
        switchscene.change(actionEvent, "home.fxml");
    }

    @FXML
    public void onRefresh(ActionEvent actionEvent) {
        if (txtSearch != null) {
            txtSearch.clear();
        }
        loadData();
    }

}