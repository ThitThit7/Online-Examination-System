package com.example.examproject.student;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examDAO.examDAO;
import examModel.examRowModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class studentDashboardController {

    @FXML private Label lblNoExam;
    @FXML private Label lblPendingCount;

    @FXML private FlowPane pendingContainer;

    private List<examRowModel> pendingExams = new ArrayList<>();
    private List<examRowModel> completedExams= new ArrayList<>();

    private final examDAO dao = new examDAO();

    @FXML
    public void initialize() {
        loadDashboard();
    }

    @FXML
    private void onRefreshDashboard(ActionEvent event) {
        loadDashboard();
    }

    private void loadDashboard() {
        if (!StudentSession.isStudentLogin()) { //no student
            showNoExam();
            return;
        }

        loadExamCards(StudentSession.getStudentId(), StudentSession.getCourseId(), StudentSession.getYear());
    }

    private void loadExamCards(int studentId, int courseId, String year) {

        if (year == null || year.trim().isEmpty()) {
            showNoExam();
            return;
        }

        int yearInt = Integer.parseInt(year.substring(0, 1));

        List<examRowModel> exams = dao.getStudentDashboardExams(studentId, courseId, yearInt);

        pendingContainer.getChildren().clear();

        pendingExams.clear();
        completedExams.clear();

        if (exams == null || exams.isEmpty()) {
            showNoExam();
            return;
        }

        for (examRowModel exam : exams) {
            if (exam.isAnswered()) {
                completedExams.add(exam);
            } else {
                pendingExams.add(exam);
            }
        }
        applyFilter();
    }

    private void applyFilter() {

        pendingContainer.getChildren().clear();

        int pendingCount = 0;

        //exam exists
        for (examRowModel exam : pendingExams) {
            pendingContainer.getChildren().add(createPendingExamCard(exam));
            pendingCount++;
        }

        lblPendingCount.setText(String.valueOf(pendingCount));

        //no exam
        if (pendingCount == 0) {
            pendingContainer.getChildren().add(
                    createEmptyCard("No Pending Exams", "You have already completed all available exams.", true)
            );
        }
    }

    private String formatDate(examRowModel exam) {
        if (exam.getDate() == null) {
            return "-";
        }

        LocalDate localDate = exam.getDate().toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        String dateStr = localDate.format(formatter);
        return dateStr;
    }

    private HBox createInfoRow(String key, String value) {
        Label lblKey = new Label(key + ":");
        lblKey.getStyleClass().add("exam-key");

        Label lblValue = new Label(value == null ? "-" : value);
        lblValue.getStyleClass().add("exam-val");
        lblValue.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        return new HBox(10, lblKey, spacer, lblValue);
    }

    private VBox createPendingExamCard(examRowModel exam) {
        VBox card = new VBox(12);
        card.getStyleClass().addAll("exam-card", "pending-card");
        card.setPrefWidth(340);
        card.setPadding(new Insets(18));

        Label title = new Label(exam.getTitle());
        title.getStyleClass().add("exam-title");

        Label badge = new Label("Not Answered");
        badge.getStyleClass().add("badge-pending");

        HBox header = new HBox(10, title);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(spacer, badge);

        Label note = new Label("Ready to take this exam");
        note.getStyleClass().add("pending-note");

        VBox info = new VBox(8);
        info.getChildren().addAll(
                createInfoRow("Department", exam.getDepartment()),
                createInfoRow("Subject", exam.getSubject()),
                createInfoRow("Year", DateUtil.formatYear(exam.getYear())),
                createInfoRow("Date", formatDate(exam)),
                createInfoRow("Duration", exam.getDuration() + (exam.getDuration() == 1 ? " min" : " mins"))
        );

        Button startBtn = new Button("Start Exam");
        startBtn.getStyleClass().add("start-btn");
        startBtn.setMaxWidth(Double.MAX_VALUE);
        startBtn.setOnAction(e -> onStartExam(e, exam));

        card.getChildren().addAll(header, note, info, startBtn);
        return card;
    }


    public static VBox createEmptyCard(String titleText, String descText, boolean isPending) {
        VBox box = new VBox(8);
        box.getStyleClass().add("empty-card");
        box.getStyleClass().add(isPending ? "empty-card-pending" : "empty-card-completed");
        box.setPrefWidth(350);
        box.setPadding(new Insets(24));

        Label title = new Label(titleText);
        title.getStyleClass().add("empty-title");

        Label desc = new Label(descText);
        desc.getStyleClass().add("empty-desc");
        desc.setWrapText(true);

        box.getChildren().addAll(title, desc);
        return box;
    }

    private void showNoExam() {
        pendingContainer.getChildren().clear();

        lblNoExam.setVisible(true);
        lblNoExam.setManaged(true);

        lblPendingCount.setText("0");
    }

    private void onStartExam(ActionEvent event, examRowModel exam) {

        if (exam == null)
            return;

        FXMLLoader loader = changeScene(event, "answer_sheet.fxml");
        answerSheetController controller = loader.getController();
        controller.setCurrentExamId(exam.getId());
    }

    public static FXMLLoader changeScene(ActionEvent event, String fxmlFile) {
        try {

            FXMLLoader loader = new FXMLLoader(
                    switchscene.class.getResource("/com/example/examproject/" + fxmlFile)
            );

            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();

            if (scene == null) {
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            // fullscreen
            stage.setFullScreenExitHint("");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreen(true);

            stage.toFront();
            stage.requestFocus();

            return loader;

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void goCompletedExams(ActionEvent event) {
        switchscene.change(event,"completed_exams.fxml");
    }

    public void goMissedExams(ActionEvent event) {
        switchscene.change(event,"missed_exams.fxml");
    }
}