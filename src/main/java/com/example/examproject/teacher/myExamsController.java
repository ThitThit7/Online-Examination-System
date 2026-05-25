package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.examDAO;
import examModel.examTypeRowModel;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCombination;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class myExamsController {

    @FXML private Label lblAvatar;
    @FXML private Label lblUser;
    @FXML private Label lblMessage;

    @FXML private TableView<examTypeRowModel> tblExams;
    @FXML private TableColumn<examTypeRowModel, Integer> colNo;
    @FXML private TableColumn<examTypeRowModel, String> colTitle;
    @FXML private TableColumn<examTypeRowModel, String> colSubject;
    @FXML private TableColumn<examTypeRowModel, Date> colDate;
    @FXML private TableColumn<examTypeRowModel, String> colYear;
    @FXML private TextField txtSearch;

    @FXML
    public void initialize() {

        //resize column as table view
        tblExams.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        String teacherName = TeacherSession.getTeacherName();
        lblUser.setText("Welcome " + teacherName);
        lblAvatar.setText(teacherNavController.getAvatarLetter(teacherName));

        colNo.setCellValueFactory(cell ->
                new ReadOnlyObjectWrapper<>(tblExams.getItems().indexOf(cell.getValue()) + 1)
        );

        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colSubject.setCellValueFactory(new PropertyValueFactory<>("subject"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        colDate.setCellFactory(col -> new TableCell<>() {
            private final SimpleDateFormat fmt = new SimpleDateFormat("dd-MM-yyyy");
            @Override
            protected void updateItem(Date item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText("");
                else setText(fmt.format(item));
            }
        });

        colYear.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(formatYear(cellData.getValue().getYear())));

        if (txtSearch != null) {
            txtSearch.textProperty().addListener((obs, oldValue, newValue) -> applyFilter());
        }
        loadExams();
    }


    private final List<examTypeRowModel> allExams = new ArrayList<>();
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd-MM-yyyy");

    private void loadExams() {
        try {
            int teacherId = TeacherSession.getTeacherId();

            examDAO dao = new examDAO();
            List<examTypeRowModel> list = dao.getSubmittedExam(teacherId);

            allExams.clear();
            allExams.addAll(list);

            applyFilter();

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error: " + e.getMessage());
        }
    }

    private void applyFilter() {
        String keyword = txtSearch == null || txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();

        ObservableList<examTypeRowModel> filtered = FXCollections.observableArrayList();

        for (examTypeRowModel exam : allExams) {
            if (matchesSearch(exam, keyword)) {
                filtered.add(exam);
            }
        }

        tblExams.setItems(filtered);

        if (keyword.isBlank()) {
            lblMessage.setText("Total: " + filtered.size() + (filtered.size() == 1 ? " exam" : " exams"));
        } else if (filtered.isEmpty()) {
            lblMessage.setText("No exams match your search.");
        } else {
            lblMessage.setText("Found: " + filtered.size() + (filtered.size() == 1 ? " exam" : " exams"));
        }
    }

    private boolean matchesSearch(examTypeRowModel exam, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String title = exam.getTitle() == null ? "" : exam.getTitle().toLowerCase();
        String subject = exam.getSubject() == null ? "" : exam.getSubject().toLowerCase();
        String year = formatYear(exam.getYear()).toLowerCase();
        String date = exam.getDate() == null ? "" : fmt.format(exam.getDate()).toLowerCase();

        return title.contains(keyword) || subject.contains(keyword)
                || year.contains(keyword) || date.contains(keyword);
    }

    public static String formatYear(int year) {

        switch (year) {
            case 1:
                return year+"st Year";
            case 2:
                return year+"nd Year";
            case 3:
                return year+"rd Year";
            default:
                return year+"th Year";

        }
    }


    @FXML
    public void onRefresh(ActionEvent e) {
        if (txtSearch != null) {
            txtSearch.clear();
        }
        loadExams();
    }

    @FXML
    public void onViewQuestions(ActionEvent e) {
        examTypeRowModel exam = tblExams.getSelectionModel().getSelectedItem(); //row selected
        if (exam == null) {
            lblMessage.setText("Please select an exam first.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(switchscene.class.getResource("/com/example/examproject/my_question.fxml"));
            Parent root = loader.load();

            myQuestionController mqc = loader.getController();
            mqc.setExamInfo(exam.getId(), exam.getTitle());

            // current stage
            Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();

            if (scene == null) {
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
                stage.setScene(scene);
            } else {
                // only swap root to avoid flash
                scene.setRoot(root);
            }

            // keep fullscreen
            stage.setFullScreenExitHint("");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreen(true);

            stage.toFront();
            stage.requestFocus();

        } catch (IOException exception) {
            throw new RuntimeException(exception);
        }
    }

    @FXML public void onDashboard(ActionEvent e) {
        switchscene.change(e, "teacher_dashboard.fxml");
    }

    @FXML public void onLogout(ActionEvent e) {
        TeacherSession.clear();
        switchscene.change(e, "home.fxml"); }
}

