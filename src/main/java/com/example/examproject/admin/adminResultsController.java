package com.example.examproject.admin;

import examDAO.resultDAO;
import examModel.teacherResultRowModel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class adminResultsController {

    @FXML private ComboBox<String> cbDepartment;
    @FXML private ComboBox<String> cbYear;
    @FXML private ComboBox<String> cbSubject;
    @FXML private ComboBox<String> cbExam;
    @FXML private TextField txtSearch;

    @FXML private TableView<teacherResultRowModel> resultTable;
    @FXML private TableColumn<teacherResultRowModel, Integer> colNo;
    @FXML private TableColumn<teacherResultRowModel, String> colStudentName;
    @FXML private TableColumn<teacherResultRowModel, String> colEmail;
    @FXML private TableColumn<teacherResultRowModel, String> colDepartment;
    @FXML private TableColumn<teacherResultRowModel, String> colYear;
    @FXML private TableColumn<teacherResultRowModel, String> colSubject;
    @FXML private TableColumn<teacherResultRowModel, String> colExam;
    @FXML private TableColumn<teacherResultRowModel, Integer> colMark;
    @FXML private TableColumn<teacherResultRowModel, Integer> colWrong;
    @FXML private TableColumn<teacherResultRowModel, String> colPercentage;
    @FXML private TableColumn<teacherResultRowModel, String> colGrade;

    @FXML private Label lblSelectedFilters;
    @FXML private Label lblStatus;

    @FXML private Label lblTopGrade;
    @FXML private Label lblBestExam;
    @FXML private Label lblLowestExam;

    @FXML private javafx.scene.chart.CategoryAxis gradeXAxis;
    @FXML private javafx.scene.chart.NumberAxis gradeYAxis;

    @FXML private javafx.scene.chart.BarChart<String, Number> gradeChart;

    private final resultDAO resultDao = new resultDAO();
    private final ObservableList<teacherResultRowModel> resultData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colNo.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colStudentName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colSubject.setCellValueFactory(new PropertyValueFactory<>("subjectName"));
        colExam.setCellValueFactory(new PropertyValueFactory<>("examTitle"));
        colMark.setCellValueFactory(new PropertyValueFactory<>("mark"));
        colWrong.setCellValueFactory(new PropertyValueFactory<>("wrong"));
        colPercentage.setCellValueFactory(new PropertyValueFactory<>("percentage"));
        colGrade.setCellValueFactory(new PropertyValueFactory<>("grade"));

        resultTable.setItems(resultData);
        resultTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        resultTable.setFixedCellSize(42);
        resultTable.setPlaceholder(new Label("No result data found."));

        gradeXAxis.setLabel("Grade");
        gradeYAxis.setLabel("Count");
        gradeYAxis.setAutoRanging(true);
        gradeYAxis.setForceZeroInRange(true);

        setRowColorByGrade();

        //combo box change
        cbDepartment.setOnAction(e -> onDepartmentChanged());
        cbYear.setOnAction(e -> onYearChanged());
        cbSubject.setOnAction(e -> onSubjectChanged());
        cbExam.setOnAction(e -> applyFilters());

        // listen user typing
        txtSearch.textProperty().addListener((obs, oldValue, newValue) -> applyFilters());

        loadFilterData();
        applyFilters();
    }

    //row color by grade
    private void setRowColorByGrade() {
        resultTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(teacherResultRowModel item, boolean empty) {
                super.updateItem(item, empty);

                getStyleClass().removeAll("row-excellent", "row-good","row-pass", "row-fail");

                if (empty || item == null) {
                    setStyle("");
                } else {
                    String grade = item.getGrade();

                    if ("Excellent".equalsIgnoreCase(grade)) {
                        getStyleClass().add("row-excellent");
                    } else if ("Good".equalsIgnoreCase(grade)) {
                        getStyleClass().add("row-good");
                    } else if ("Pass".equalsIgnoreCase(grade)) {
                        getStyleClass().add("row-pass");
                    } else if ("Fail".equalsIgnoreCase(grade)) {
                        getStyleClass().add("row-fail");
                    }
                }
            }
        });
    }

    private void loadFilterData() {
        cbDepartment.getItems().clear();
        cbYear.getItems().clear();

        cbDepartment.getItems().add("All Departments");
        cbDepartment.getItems().addAll(resultDao.getAllDepartments());

        cbYear.getItems().add("All Years");
        cbYear.getItems().addAll(resultDao.getAllYears());

        cbDepartment.setValue("All Departments");
        cbYear.setValue("All Years");

        loadSubjectOptions();
        loadExamOptions();
    }

    private void onDepartmentChanged() {
        loadSubjectOptions(); //subject filter
        loadExamOptions(); //exam filter
        applyFilters();
    }

    private void onYearChanged() {
        loadExamOptions();
        applyFilters();
    }

    private void onSubjectChanged() {
        loadExamOptions();
        applyFilters();
    }

    private void loadSubjectOptions() {
        String department = cbDepartment.getValue();
        List<String> subjects = resultDao.getSubjectsByDepartment(department);

        String sub = cbSubject.getValue();

        cbSubject.getItems().clear();
        cbSubject.getItems().add("All Subjects");
        cbSubject.getItems().addAll(subjects);

        if (sub != null && cbSubject.getItems().contains(sub)) {
            cbSubject.setValue(sub);
        } else {
            cbSubject.setValue("All Subjects");
        }
    }

    private void loadExamOptions() {
        String department = cbDepartment.getValue();
        String year = cbYear.getValue();
        String subject = cbSubject.getValue();

        List<String> exams = resultDao.getExamsByFilters(department, year, subject);

        String exam = cbExam.getValue();

        cbExam.getItems().clear();
        cbExam.getItems().add("All Exams");
        cbExam.getItems().addAll(exams);

        if (exam != null && cbExam.getItems().contains(exam)) {
            cbExam.setValue(exam);
        } else {
            cbExam.setValue("All Exams");
        }
    }

    //search
    private void applyFilters() {
        String department = cbDepartment.getValue();
        String year = cbYear.getValue();
        String subject = cbSubject.getValue();
        String exam = cbExam.getValue();
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim();

        List<teacherResultRowModel> rows = resultDao.getFilteredAdminResults(department, year, subject, exam, keyword);

        resultData.setAll(rows);
        updateHeader();
        updateSummary(rows);
        updateChart(rows);

        if (rows.isEmpty()) {
            lblStatus.setText("No result data found.");
        } else {
            lblStatus.setText("");
        }
    }

    private void updateHeader() {
        lblSelectedFilters.setText(
                "Results View  •  "
                        + safe(cbDepartment.getValue(), "All Departments") + "  •  "
                        + safe(cbSubject.getValue(), "All Subjects") + "  •  "
                        + safe(cbYear.getValue(), "All Years") + "  •  "
                        + safe(cbExam.getValue(), "All Exams")
        );
    }

    private String safe(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private void updateSummary(List<teacherResultRowModel> rows) {

        if (rows == null || rows.isEmpty()) {
            lblTopGrade.setText("-");
            lblBestExam.setText("-");
            lblLowestExam.setText("-");
            return;
        }

        //get top grade from all exams
        String topGrade = rows.stream()
                .map(teacherResultRowModel::getGrade)
                .collect(Collectors.groupingBy(g -> g, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");

        lblTopGrade.setText(topGrade);

        Map<String, Double> examAverageMap = rows.stream()
                .collect(Collectors.groupingBy(
                        teacherResultRowModel::getExamTitle,
                        Collectors.averagingDouble(r -> parsePercent(r.getPercentage()))
                ));

        //only exam or not
        if (examAverageMap.size() <= 1) {
            lblBestExam.setText("-");
            lblLowestExam.setText("-");
            return;
        }

        String bestExam = examAverageMap.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");

        String lowestExam = examAverageMap.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");

        lblBestExam.setText(bestExam);
        lblLowestExam.setText(lowestExam);
    }

    private double parsePercent(String value) {
        try {
            return Double.parseDouble(value.replace("%", "").trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void updateChart(List<teacherResultRowModel> rows) {
        gradeChart.getData().clear();

        if (rows == null || rows.isEmpty()) {
            return;
        }

        long excellent = rows.stream()
                .filter(r -> r.getGrade() != null && r.getGrade().trim().equalsIgnoreCase("Excellent"))
                .count();

        long good = rows.stream()
                .filter(r -> r.getGrade() != null && r.getGrade().trim().equalsIgnoreCase("Good"))
                .count();

        long pass = rows.stream()
                .filter(r -> r.getGrade() != null && r.getGrade().trim().equalsIgnoreCase("Pass"))
                .count();

        long fail = rows.stream()
                .filter(r -> r.getGrade() != null && r.getGrade().trim().equalsIgnoreCase("Fail"))
                .count();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        XYChart.Data<String, Number> d1 = new XYChart.Data<>("Excellent", excellent);
        XYChart.Data<String, Number> d2 = new XYChart.Data<>("Good", good);
        XYChart.Data<String, Number> d3 = new XYChart.Data<>("Pass", pass);
        XYChart.Data<String, Number> d4 = new XYChart.Data<>("Fail", fail);

        series.getData().addAll(d1, d2, d3, d4);

        gradeChart.getData().add(series);

        gradeChart.applyCss();
        gradeChart.layout();

        javafx.application.Platform.runLater(() -> {
            if (d1.getNode() != null) {
                d1.getNode().setStyle("-fx-bar-fill: #2e7d32;"); //excellent color
            }
            if (d2.getNode() != null) {
                d2.getNode().setStyle("-fx-bar-fill: #1565c0;"); //good color
            }
            if (d3.getNode() != null) {
                d3.getNode().setStyle("-fx-bar-fill: #f9a825;"); //pass color
            }
            if (d4.getNode() != null) {
                d4.getNode().setStyle("-fx-bar-fill: #c62828;"); //fail color
            }
        });
    }

    @FXML
    private void onRefresh() {
        txtSearch.clear();

        cbDepartment.setValue("All Departments");
        cbYear.setValue("All Years");

        loadSubjectOptions();
        cbSubject.setValue("All Subjects");

        loadExamOptions();
        cbExam.setValue("All Exams");

        applyFilters();
    }
}