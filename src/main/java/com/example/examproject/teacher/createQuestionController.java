package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.examDAO;
import examModel.examTypeRowModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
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

public class createQuestionController {

    @FXML private FlowPane examCardContainer;
    @FXML private Label lblMsg;
    @FXML private TextField txtSearch;

    private final examDAO examDao = new examDAO();
    private List<examTypeRowModel> allExamList = new ArrayList<>();

    @FXML
    public void initialize() {
        loadExamCards();
    }

    @FXML
    private void onRefresh() {
        if (txtSearch != null) {
            txtSearch.clear();
        }
        loadExamCards();
    }

    @FXML
    private void onSearchChanged() {
        filterExamCards();
    }

    private void loadExamCards() {
        try {
            examCardContainer.getChildren().clear();
            lblMsg.setText("");

            int teacherId = TeacherSession.getTeacherId();
            allExamList = examDao.getMyExamRows(teacherId);

            if (allExamList == null || allExamList.isEmpty()) {
                lblMsg.setText("No exams found.");
                return;
            }

            showCards(allExamList);

        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setText("Error loading exams.");
        }
    }

    private void filterExamCards() {
        try {
            String keyword = txtSearch == null ? "" : txtSearch.getText().trim().toLowerCase();

            if (keyword.isEmpty()) {
                showCards(allExamList);
                return;
            }

            List<examTypeRowModel> filtered = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

            for (examTypeRowModel row : allExamList) {
                String title = safe(row.getTitle());
                String subject = safe(row.getSubject());
                String year = formatYear(row.getYear()).toLowerCase();
                String dateText = row.getDate() == null ? "" : row.getDate().toLocalDate().format(formatter).toLowerCase();

                if (title.contains(keyword)
                        || subject.contains(keyword)
                        || year.contains(keyword)
                        || dateText.contains(keyword)) {
                    filtered.add(row);
                }
            }

            showCards(filtered);

            if (filtered.isEmpty()) {
                lblMsg.setText("No matching exams found.");
            } else {
                lblMsg.setText("");
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setText("Search failed.");
        }
    }

    private void showCards(List<examTypeRowModel> list) {
        examCardContainer.getChildren().clear();

        for (examTypeRowModel row : list) {
            examCardContainer.getChildren().add(createExamCard(row));
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private VBox createExamCard(examTypeRowModel row) {
        VBox card = new VBox(10);
        card.getStyleClass().add("exam-card");
        card.setPrefWidth(340);
        card.setMinHeight(320);

        Label lblTitle = new Label(row.getTitle());
        lblTitle.getStyleClass().add("exam-title");

        Label lblDept = new Label("Department: " + row.getDepartment());
        lblDept.getStyleClass().add("exam-info");

        Label lblSubject = new Label("Subject: " + row.getSubject());
        lblSubject.getStyleClass().add("exam-info");

        Label lblYear = new Label("Year: " + formatYear(row.getYear()));
        lblYear.getStyleClass().add("exam-info");

        String formattedDate = "-";
        if (row.getDate() != null) {
            LocalDate date = row.getDate().toLocalDate();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            formattedDate = date.format(formatter);
        }

        Label lblDate = new Label("Date: " + formattedDate);
        lblDate.getStyleClass().add("exam-info");

        Label lblDuration = new Label("Duration: " + row.getDuration() + " mins");
        lblDuration.getStyleClass().add("exam-info");

        Label lblStatus = new Label(row.getStatus());
        if ("SUBMIT".equalsIgnoreCase(row.getStatus())) {
            lblStatus.getStyleClass().add("status-submit");
        } else {
            lblStatus.getStyleClass().add("status-draft");
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnView = new Button("View");
        btnView.getStyleClass().addAll("action-btn", "view-btn");
        btnView.setPrefWidth(90);
        btnView.setOnAction(e -> openViewQuestions(e, row));

        Button btnAdd = new Button("Add");
        btnAdd.getStyleClass().addAll("action-btn", "add-btn");
        btnAdd.setPrefWidth(78);
        btnAdd.setOnAction(e -> openAddQuestions(e, row));

        Button btnCopy = new Button("Copy");
        btnCopy.getStyleClass().addAll("action-btn", "copy-btn");
        btnCopy.setPrefWidth(90);
        btnCopy.setOnAction(e -> copyExam(row));

        MenuButton btnMore = new MenuButton("More");
        btnMore.getStyleClass().addAll("action-btn", "more-btn");
        btnMore.setPrefWidth(90);

        MenuItem miEdit = new MenuItem("Edit");
        miEdit.getStyleClass().add("edit-item");
        miEdit.setOnAction(e -> openEditExam(btnMore, row));

        MenuItem miCopy = new MenuItem("Copy");
        miCopy.getStyleClass().add("copy-item");
        miCopy.setOnAction(e -> copyExam(row));

        MenuItem miDelete = new MenuItem("Delete");
        miDelete.getStyleClass().add("danger-item");
        miDelete.setOnAction(e -> deleteExam(btnMore, row));



        HBox actionBox;

        if ("DRAFT".equalsIgnoreCase(row.getStatus())) {
            btnMore.getItems().addAll(miEdit, miCopy, miDelete);
            actionBox = new HBox(10, btnView, btnAdd, btnMore);
        } else {
            btnMore.getItems().addAll(miEdit, miDelete);
            actionBox = new HBox(10, btnView, btnCopy, btnMore);
        }

        actionBox.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
                lblTitle,
                lblDept,
                lblSubject,
                lblYear,
                lblDate,
                lblDuration,
                lblStatus,
                spacer,
                actionBox
        );

        return card;
    }

    private void deleteExam(Node ownerNode, examTypeRowModel row) {
        try {
            boolean confirm = switchscene.confirmDelete(
                    ownerNode,
                    "Are you sure you want to delete this exam?\nThis action cannot be undone."
            );

            if (!confirm) return;

            boolean ok = examDao.deleteExam(row.getId());

            if (ok) {
                lblMsg.setStyle("-fx-text-fill: green;");
                lblMsg.setText("Exam deleted successfully.");
                loadExamCards();
            } else {
                lblMsg.setStyle("-fx-text-fill: #b00020;");
                lblMsg.setText("Delete failed.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setStyle("-fx-text-fill: #b00020;");
            lblMsg.setText("Error deleting exam.");
        }
    }


    private void openViewQuestions(ActionEvent event, examTypeRowModel row) {
        try {
            TeacherSession.setCurrentExamId(row.getId());
            change(event, "view_question.fxml", row.getId(), row.getTitle());
        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setText("Cannot open questions.");
        }
    }

    private void openAddQuestions(ActionEvent event, examTypeRowModel row) {
        try {
            TeacherSession.setCurrentExamId(row.getId());
            change(event, "add_question.fxml", row.getId(), row.getTitle());
        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setText("Cannot open add question page.");
        }
    }

    private void openEditExam(Node ownerNode, examTypeRowModel row) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    switchscene.class.getResource("/com/example/examproject/create_exam.fxml")
            );
            Parent root = loader.load();

            createExamController controller = loader.getController();
            controller.setEditData(row);

            Stage stage = (Stage) ownerNode.getScene().getWindow();
            Scene scene = stage.getScene();

            if (scene == null) {
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            stage.setFullScreenExitHint("");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreen(true);

        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setText("Cannot open edit page.");
        }
    }

    private void copyExam(examTypeRowModel row) {
        try {
            int teacherId = TeacherSession.getTeacherId();
            boolean ok = examDao.copyExamWithQuestions(row.getId(), teacherId);

            if (ok) {
                lblMsg.setText("Exam copied successfully.");
                loadExamCards();
            } else {
                lblMsg.setText("Exam copy failed.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setText("Error copying exam.");
        }
    }

    private String formatYear(int year) {
        switch (year) {
            case 1: return "1st year";
            case 2: return "2nd year";
            case 3: return "3rd year";
            case 4: return "4th year";
            case 5: return "5th year";
            default: return year + "th year";
        }
    }

    public static void change(ActionEvent event, String fxmlFile, int examId, String examName) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    switchscene.class.getResource("/com/example/examproject/" + fxmlFile)
            );
            Parent root = loader.load();

            Object controller = loader.getController();

            if (controller instanceof viewQuestionController) {
                ((viewQuestionController) controller).setExamInfo(examId, examName);
            }

            if (controller instanceof addQuestionController) {
                ((addQuestionController) controller).setExamInfo(examId, examName);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = stage.getScene();

            if (scene == null) {
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
                stage.setScene(scene);
            } else {
                scene.setRoot(root);
            }

            stage.setFullScreenExitHint("");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreen(true);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}