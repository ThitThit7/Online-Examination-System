package com.example.examproject.admin;

import com.example.examproject.switchscene;
import examDAO.resultDAO;
import examDAO.studentDAO;
import examModel.studentModel;
import examModel.studentReportRowModel;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.event.ActionEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;

public class studentReportDetailController {

    @FXML private Label lblName;
    @FXML private Label lblEmail;
    @FXML private Label lblDept;
    @FXML private Label lblYear;
    @FXML private Label lblStatus;

    @FXML private Label lblTotalExams;
    @FXML private Label lblAveragePercent;
    @FXML private Label lblAverageGrade;

    @FXML private TableView<studentReportRowModel> resultTable;
    @FXML private TableColumn<studentReportRowModel, Integer> colNo;
    @FXML private TableColumn<studentReportRowModel, String> colExam;
    @FXML private TableColumn<studentReportRowModel, String> colSubject;
    @FXML private TableColumn<studentReportRowModel, String> colDate;
    @FXML private TableColumn<studentReportRowModel, Integer> colMark;
    @FXML private TableColumn<studentReportRowModel, Integer> colWrong;
    @FXML private TableColumn<studentReportRowModel, Integer> colFullMark;
    @FXML private TableColumn<studentReportRowModel, String> colPercent;
    @FXML private TableColumn<studentReportRowModel, String> colGrade;
    @FXML private TableColumn<studentReportRowModel, String> colRank;

    private final ObservableList<studentReportRowModel> data = FXCollections.observableArrayList();

    studentDAO studentDao = new studentDAO();
    resultDAO resultDao = new resultDAO();

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");

    private int studentId;

    private studentModel currentStudent;
    private List<studentReportRowModel> currentResults;

    @FXML
    public void initialize() {
        colNo.setSortable(false);
        colExam.setSortable(false);
        colSubject.setSortable(false);
        colDate.setSortable(false);
        colMark.setSortable(false);
        colWrong.setSortable(false);
        colFullMark.setSortable(false);
        colPercent.setSortable(false);
        colGrade.setSortable(false);
        colRank.setSortable(false);

        resultTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        resultTable.setFixedCellSize(42);
        resultTable.setStyle("-fx-font-size: 15px;");

        setupTable();
        resultTable.setItems(data);
    }

    private void setupTable() {
        colNo.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getNo()).asObject()
        );

        colExam.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getExamTitle())
        );

        colSubject.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getSubject())
        );

        colExam.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTooltip(new Tooltip(item));
                }
            }
        });

        colSubject.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setTooltip(new Tooltip(item));
                }
            }
        });

        colDate.setCellValueFactory(c -> {
            if (c.getValue().getDate() == null) {
                return new SimpleStringProperty("-");
            }
            return new SimpleStringProperty(dateFormat.format(c.getValue().getDate()));
        });

        colMark.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getMark()).asObject()
        );

        colWrong.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getWrong()).asObject()
        );

        colFullMark.setCellValueFactory(c ->
                new SimpleIntegerProperty(c.getValue().getFullMark()).asObject()
        );

        colPercent.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getPercentageText())
        );

        colGrade.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getGrade())
        );

        colRank.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getRank())
        );
    }

    public void setStudent(int studentId) {
        this.studentId = studentId;
        loadStudentInfo();
        loadStudentResults();
    }

    private void loadStudentInfo() {
        try {
            studentModel student = studentDao.getStudentById(studentId);

            if (student == null) {
                lblStatus.setText("Student not found.");
                clearStudentInfo();
                currentStudent = null;
                return;
            }

            currentStudent = student;

            lblName.setText("Name: " + safe(student.getName()));
            lblEmail.setText("Email: " + safe(student.getEmail()));
            lblDept.setText("Department: " + safe(student.getDepartment()));
            lblYear.setText("Year: " + safe(student.getYear()));
            lblStatus.setText("");

        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Failed to load student info.");
            clearStudentInfo();
            currentStudent = null;
        }
    }

    private void clearStudentInfo() {
        lblName.setText("Name: -");
        lblEmail.setText("Email: -");
        lblDept.setText("Department: -");
        lblYear.setText("Year: -");
    }

    private void loadStudentResults() {
        try {
            List<studentReportRowModel> list = resultDao.getStudentReportRows(studentId);

            data.clear();
            currentResults = list;

            if (list == null || list.isEmpty()) {
                lblTotalExams.setText("Total Exams: 0");
                lblAveragePercent.setText("Average: 0.0%");
                lblAverageGrade.setText("Grade: -");
                lblStatus.setText("No exam results found for this student.");
                return;
            }

            data.addAll(list);
            updateSummary(list);
            lblStatus.setText("");

        } catch (Exception e) {
            e.printStackTrace();
            data.clear();
            currentResults = null;
            lblTotalExams.setText("Total Exams: 0");
            lblAveragePercent.setText("Average: 0.0%");
            lblAverageGrade.setText("Grade: -");
            lblStatus.setText("Failed to load student results.");
        }
    }

    private void updateSummary(List<studentReportRowModel> list) {
        int totalExams = list.size();

        double avgPercent = list.stream()
                .mapToDouble(studentReportRowModel::getPercentage)
                .average()
                .orElse(0);

        String avgGrade;
        if (avgPercent >= 80) {
            avgGrade = "Excellent";
        } else if (avgPercent >= 70) {
            avgGrade = "Good";
        } else if (avgPercent >= 50) {
            avgGrade = "Pass";
        } else {
            avgGrade = "Fail";
        }

        lblTotalExams.setText("Total Exams: " + totalExams);
        lblAveragePercent.setText("Average: " + String.format("%.1f%%", avgPercent));
        lblAverageGrade.setText("Grade: " + avgGrade);
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    @FXML
    private void onResetReport(ActionEvent event) {
        showResetConfirmDialog((Node) event.getSource());
    }

    @FXML
    private void onGenerateReport(ActionEvent event) {
        try {
            File pdfFile = buildPdfReport();

            resultDao.markResultsAsReported(studentId, currentResults);
            loadStudentResults();
            showReportReadyDialog((Node) event.getSource(), pdfFile);

        } catch (Exception e) {
            e.printStackTrace();
            showErrorDialog((Node) event.getSource(),
                    "Report Generate Failed",
                    e.getMessage() == null ? "Unknown error" : e.getMessage());
        }
    }

    //report alert
    private void showReportReadyDialog(Node ownerNode, File pdfFile) {
        Stage owner = (Stage) ownerNode.getScene().getWindow();

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle("Report Ready");
        dialog.setResizable(false);

        Label lblHeader = new Label("Student report is ready.");
        Label lblContent = new Label("You can send this report to the student's email now.");
        lblContent.setWrapText(true);

        Button btnSendEmail = new Button("📧 Send Email");
        Button btnClose = new Button("❎ Close");

        btnSendEmail.getStyleClass().addAll("dialog-btn", "dialog-btn-send");
        btnClose.getStyleClass().addAll("dialog-btn", "dialog-btn-close");

        btnSendEmail.setOnAction(e -> {
            try {
                sendEmailWithPdf(pdfFile);

                lblHeader.setText("Email sent successfully!");
                lblHeader.getStyleClass().removeAll("error-text");
                if (!lblHeader.getStyleClass().contains("success-text")) {
                    lblHeader.getStyleClass().add("success-text");
                }
                lblContent.setText("The report has been sent to " + currentStudent.getEmail());

                btnSendEmail.setText("✔️ Sent");
                btnSendEmail.setDisable(true);

            } catch (Exception ex) {
                lblHeader.setText("Send email failed.");
                lblHeader.getStyleClass().removeAll("success-text");
                if (!lblHeader.getStyleClass().contains("error-text")) {
                    lblHeader.getStyleClass().add("error-text");
                }
                lblContent.setText(ex.getMessage() == null ? "Unknown error" : ex.getMessage());
            }
        });

        btnClose.setOnAction(e -> dialog.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonBox = new HBox(12, btnSendEmail, spacer, btnClose);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(16, lblHeader, lblContent, buttonBox);
        root.getStyleClass().add("report-dialog-root");
        lblHeader.getStyleClass().addAll("report-dialog-header", "success-text");
        lblContent.getStyleClass().add("report-dialog-content");

        Scene scene = new Scene(root, 430, 165);
        scene.getStylesheets().add(
                getClass().getResource("/com/example/examproject/student_report_detail.css").toExternalForm()
        );

        dialog.setScene(scene);
        dialog.showAndWait();

        owner.toFront();
        owner.requestFocus();
    }

    //reset alert
    private void showResetConfirmDialog(Node ownerNode) {
        Stage owner = (Stage) ownerNode.getScene().getWindow();

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle("Reset Report");
        dialog.setResizable(false);

        Label lblHeader = new Label("Reset this report?");
        Label lblContent = new Label("This will allow this student's report to be generated again.");
        lblContent.setWrapText(true);

        Button btnYes = new Button("\uD83D\uDD04 Yes, Reset");
        Button btnCancel = new Button("❎ Cancel");

        btnYes.getStyleClass().addAll("dialog-btn", "dialog-btn-reset");
        btnCancel.getStyleClass().addAll("dialog-btn", "dialog-btn-close");

        btnYes.setOnAction(e -> {
            try {
                resultDao.resetReportedResults(studentId);
                loadStudentResults();
                dialog.close();

            } catch (Exception ex) {
                ex.printStackTrace();
                dialog.close();
                showErrorDialog(ownerNode, "Reset Failed", ex.getMessage() == null ? "Unknown error" : ex.getMessage());
            }
        });

        btnCancel.setOnAction(e -> dialog.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonBox = new HBox(12, btnYes, spacer, btnCancel);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(16, lblHeader, lblContent, buttonBox);
        root.getStyleClass().add("report-dialog-root");
        lblHeader.getStyleClass().add("report-dialog-header");
        lblContent.getStyleClass().add("report-dialog-content");

        Scene scene = new Scene(root, 430, 170);
        scene.getStylesheets().add(
                getClass().getResource("/com/example/examproject/student_report_detail.css").toExternalForm()
        );

        dialog.setScene(scene);
        dialog.showAndWait();

        owner.toFront();
        owner.requestFocus();
    }

    private void showErrorDialog(Node ownerNode, String title, String message) {
        Stage owner = (Stage) ownerNode.getScene().getWindow();

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle(title);
        dialog.setResizable(false);

        Label lblHeader = new Label(title);
        Label lblContent = new Label(message);
        lblContent.setWrapText(true);

        Button btnClose = new Button("Close");
        btnClose.getStyleClass().addAll("dialog-btn", "dialog-btn-close");
        btnClose.setOnAction(e -> dialog.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonBox = new HBox(spacer, btnClose);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(16, lblHeader, lblContent, buttonBox);
        root.getStyleClass().add("report-dialog-root");
        lblHeader.getStyleClass().addAll("report-dialog-header", "error-text");
        lblContent.getStyleClass().add("report-dialog-content");

        Scene scene = new Scene(root, 430, 170);
        scene.getStylesheets().add(
                getClass().getResource("/com/example/examproject/student_report_detail.css").toExternalForm()
        );

        dialog.setScene(scene);
        dialog.showAndWait();

        owner.toFront();
        owner.requestFocus();
    }

    //send email
    private void sendEmailWithPdf(File pdfFile) throws Exception {
        if (currentStudent == null || currentStudent.getEmail() == null || currentStudent.getEmail().isBlank()) {
            throw new Exception("Student email not found.");
        }

        EmailService.sendStudentReport(
                currentStudent.getEmail(),
                currentStudent.getName(),
                pdfFile
        );
    }

    private File buildPdfReport() throws Exception {
        if (currentStudent == null) {
            throw new Exception("Student not selected.");
        }

        if (currentResults == null || currentResults.isEmpty()) {
            throw new Exception("No results available for report.");
        }

        double avgPercent = currentResults.stream()
                .mapToDouble(studentReportRowModel::getPercentage)
                .average()
                .orElse(0);

        String avgGrade;
        if (avgPercent >= 80) avgGrade = "Excellent";
        else if (avgPercent >= 70) avgGrade = "Good";
        else if (avgPercent >= 50) avgGrade = "Pass";
        else avgGrade = "Fail";

        String overallRank = resultDao.getOverallRank(studentId);

        return PdfReportService.generateStudentReport(
                currentStudent.getName(),
                currentStudent.getEmail(),
                currentStudent.getDepartment(),
                currentStudent.getYear(),
                currentResults.size(),
                avgPercent,
                avgGrade,
                overallRank,
                currentResults
        );
    }

    @FXML
    private void onRefresh() {
        if (studentId > 0) {
            loadStudentInfo();
            loadStudentResults();
        }
    }

    @FXML
    private void onBack(ActionEvent event) {
        switchscene.change(event, "student_list.fxml");
    }

    @FXML
    private void onLogout(ActionEvent event) {
        switchscene.change(event, "home.fxml");
    }

    @FXML
    public void onDashboard(ActionEvent event) {
        switchscene.change(event,"admin_dashboard.fxml");
    }
}