package com.example.examproject.teacher;

import examDAO.examDAO;
import examDAO.resultDAO;
import examDAO.studentDAO;
import examModel.examTypeRowModel;
import examModel.teacherResultRowModel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class teacherResultController {

    @FXML private VBox examCardContainer;
    @FXML private TableView<teacherResultRowModel> resultTable;
    @FXML private TableColumn<teacherResultRowModel, Integer> colNo;
    @FXML private TableColumn<teacherResultRowModel, String> colStudentName;
    @FXML private TableColumn<teacherResultRowModel, String> colEmail;
    @FXML private TableColumn<teacherResultRowModel, Integer> colMark;
    @FXML private TableColumn<teacherResultRowModel, Integer> colWrong;
    @FXML private TableColumn<teacherResultRowModel, String> colPercentage;
    @FXML private TableColumn<teacherResultRowModel, String> colGrade;
    @FXML private Label lblSelectedExam;
    @FXML private Label lblStatus;
    @FXML private TextField txtSearch;

    private final ObservableList<teacherResultRowModel> resultData = FXCollections.observableArrayList();
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd-MM-yyyy");

    private final List<examTypeRowModel> allSubmittedExams = new ArrayList<>();

    private final examDAO examDao = new examDAO();
    private final resultDAO resultDao = new resultDAO();
    private final studentDAO studentDao = new studentDAO();

    private VBox activeCard = null;
    private boolean showingMissedTable = false;

    @FXML
    public void initialize() {

        resultTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        resultTable.setFixedCellSize(46);

        colNo.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colStudentName.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colMark.setCellValueFactory(new PropertyValueFactory<>("mark"));
        colWrong.setCellValueFactory(new PropertyValueFactory<>("wrong"));
        colPercentage.setCellValueFactory(new PropertyValueFactory<>("percentage"));
        colGrade.setCellValueFactory(new PropertyValueFactory<>("grade"));

        resultTable.setItems(resultData);

        // row color by grade text
        resultTable.setRowFactory(tv -> new TableRow<teacherResultRowModel>() {
            @Override
            protected void updateItem(teacherResultRowModel item, boolean empty) {
                super.updateItem(item, empty);

                getStyleClass().removeAll(
                        "row-excellent",
                        "row-good",
                        "row-pass",
                        "row-fail"
                );

                if (empty || item == null || item.getGrade() == null) {
                    return;
                }

                String grade = item.getGrade().trim().toLowerCase();

                switch (grade) {
                    case "excellent":
                        getStyleClass().add("row-excellent");
                        break;
                    case "good":
                        getStyleClass().add("row-good");
                        break;
                    case "pass":
                        getStyleClass().add("row-pass");
                        break;
                    case "fail":
                        getStyleClass().add("row-fail");
                        break;
                }
            }
        });

        // grade text color
        colGrade.setCellFactory(column -> new TableCell<teacherResultRowModel, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                setText(null);
                getStyleClass().removeAll(
                        "grade-excellent",
                        "grade-good",
                        "grade-pass",
                        "grade-fail"
                );

                if (empty || item == null) {
                    return;
                }

                setText(item);

                String grade = item.trim().toLowerCase();

                switch (grade) {
                    case "excellent":
                        getStyleClass().add("grade-excellent");
                        break;
                    case "good":
                        getStyleClass().add("grade-good");
                        break;
                    case "pass":
                        getStyleClass().add("grade-pass");
                        break;
                    case "fail":
                        getStyleClass().add("grade-fail");
                        break;
                }
            }
        });

        colMark.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setText("");
                    return;
                }

                if (showingMissedTable) {
                    setText("-");
                } else {
                    setText(item == null ? "" : String.valueOf(item));
                }
            }
        });

        colWrong.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setText("");
                    return;
                }

                if (showingMissedTable) {
                    setText("-");
                } else {
                    setText(item == null ? "" : String.valueOf(item));
                }
            }
        });

        // listen user searched text
        txtSearch.textProperty().addListener((obs, oldValue, newValue) -> onSearch());

        loadExamCards();
    }

    private void loadExamCards() {
        examCardContainer.getChildren().clear();
        allSubmittedExams.clear();

        try {
            int teacherId = TeacherSession.getTeacherId();
            List<examTypeRowModel> exams = examDao.getMyExamRows(teacherId);

            if (exams == null || exams.isEmpty()) {
                lblStatus.setText("No exams found.");
                return;
            }

            for (examTypeRowModel exam : exams) {
                if ("SUBMIT".equalsIgnoreCase(exam.getStatus())) {
                    allSubmittedExams.add(exam);
                }
            }

            renderExamCards(allSubmittedExams);

            if (allSubmittedExams.isEmpty()) {
                lblStatus.setText("No submitted exams found.");
            } else {
                lblStatus.setText("");
            }

            examTypeRowModel lastExam = allSubmittedExams.get(0);
            loadResults(lastExam);


        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Failed to load exams.");
        }
    }

    private void renderExamCards(List<examTypeRowModel> exams) {
        examCardContainer.getChildren().clear();

        if (exams == null || exams.isEmpty()) {
            Label empty = new Label("No matching exams found.");
            empty.getStyleClass().add("exam-text");
            examCardContainer.getChildren().add(new VBox(empty));
            return;
        }

        for (examTypeRowModel exam : exams) {
            examCardContainer.getChildren().add(createExamCard(exam));
        }
    }

    private VBox createExamCard(examTypeRowModel exam) {
        VBox card = new VBox(8);
        card.getStyleClass().add("exam-card");
        card.setPadding(new Insets(16));

        Label title = new Label(exam.getTitle());
        title.getStyleClass().add("exam-title");

        Label dept = new Label("Department: " + exam.getDepartment());
        dept.getStyleClass().add("exam-text");

        Label subject = new Label("Subject: " + exam.getSubject());
        subject.getStyleClass().add("exam-text");

        Label year = new Label("Year: " + myExamsController.formatYear(exam.getYear()));
        year.getStyleClass().add("exam-text");

        Date d = exam.getDate();
        Label date = new Label("Date: " + (d != null ? fmt.format(d) : "-"));
        date.getStyleClass().add("exam-text");

        Label tag = new Label("Published Exam");
        tag.getStyleClass().add("exam-tag");

        Button btnViewResults = new Button("View Results");
        btnViewResults.getStyleClass().add("view-btn");
        btnViewResults.setOnAction(e -> {
            setActiveCard(card);
            loadResults(exam);
        });

        Button btnViewMissed = new Button("View Missed");
        btnViewMissed.getStyleClass().add("missed-btn");
        btnViewMissed.setOnAction(e -> {
            setActiveCard(card);
            loadMissedStudents(exam);
        });

        HBox btnBox = new HBox(10, btnViewResults, btnViewMissed);

        card.getChildren().addAll(title, dept, subject, year, date, tag, btnBox);
        return card;
    }

    private void setActiveCard(VBox card) {
        if (activeCard != null) {
            activeCard.getStyleClass().remove("exam-card-active");
        }

        activeCard = card;

        if (!activeCard.getStyleClass().contains("exam-card-active")) {
            activeCard.getStyleClass().add("exam-card-active");
        }
    }

    private void loadResults(examTypeRowModel exam) {
        lblSelectedExam.setText("Selected Exam: " + exam.getTitle());

        showingMissedTable = false;

        List<teacherResultRowModel> rows = resultDao.getResultsByExamAndTeacher(exam.getId(), TeacherSession.getTeacherId());

        resultData.setAll(rows);
        resultTable.refresh();

        if (rows == null || rows.isEmpty()) {
            lblStatus.setText("No students have answered this exam yet.");
        } else {
            lblStatus.setText("");
        }
    }

    private void loadMissedStudents(examTypeRowModel exam) {
        lblSelectedExam.setText("Selected Exam: " + exam.getTitle() + " (Missed Students)");

        showingMissedTable = true;

        List<teacherResultRowModel> rows = studentDao.getMissedStudentsByExamAndTeacher(exam.getId(), TeacherSession.getTeacherId());

        resultData.setAll(rows);
        resultTable.refresh();

        if (rows == null || rows.isEmpty()) {
            lblStatus.setText("No missed students.");
        } else {
            lblStatus.setText("");
        }
    }

    @FXML
    private void onSearch() {
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

        if (keyword.isEmpty()) {
            renderExamCards(allSubmittedExams);
            return;
        }

        List<examTypeRowModel> filtered = new ArrayList<>();

        for (examTypeRowModel exam : allSubmittedExams) {
            String title = exam.getTitle() == null ? "" : exam.getTitle().toLowerCase();
            String subject = exam.getSubject() == null ? "" : exam.getSubject().toLowerCase();
            String department = exam.getDepartment() == null ? "" : exam.getDepartment().toLowerCase();

            if (title.contains(keyword) || subject.contains(keyword) || department.contains(keyword)) {
                filtered.add(exam);
            }
        }

        renderExamCards(filtered);
    }

    @FXML
    private void onRefresh() {
        txtSearch.clear();
        lblSelectedExam.setText("Selected Exam: -");
        lblStatus.setText("");
        showingMissedTable = false;
        resultData.clear();
        resultTable.refresh();
        activeCard = null;
        loadExamCards();
    }

}