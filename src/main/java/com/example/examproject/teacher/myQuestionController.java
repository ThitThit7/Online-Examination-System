package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.questionDAO;
import examModel.questionModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.File;
import java.net.URL;
import java.util.List;

public class myQuestionController {

    @FXML private Label lblAvatar;
    @FXML private Label lblUser;
    @FXML private Label lblExamInfo;
    @FXML private Label lblMessage;
    @FXML private VBox questionContainer;
    @FXML private ScrollPane scrollPane;

    private int examId;
    private String examName;

    @FXML
    public void initialize() {
        String teacherName = TeacherSession.getTeacherName();
        lblUser.setText("Welcome " + teacherName);
        lblAvatar.setText(teacherNavController.getAvatarLetter(teacherName));
    }

    public void setExamInfo(int examId, String examName) {
        this.examId = examId;
        this.examName = examName;

        lblExamInfo.setText("Exam: " + examName);
        loadQuestions();
    }

    private void loadQuestions() {
        try {
            int teacherId = TeacherSession.getTeacherId();
            questionDAO dao = new questionDAO();

            List<questionModel> list;

            if (examId > 0) {
                list = dao.getQuestionByExamIdAndTeacher(examId, teacherId);
            } else {
                lblMessage.setText("Please select an exam from exams.");
                questionContainer.getChildren().clear();
                return;
            }

            questionContainer.getChildren().clear();

            //no question
            if (list.isEmpty()) {
                lblMessage.setText("No access or no questions for this exam.");
                return;
            }

            for (int i = 0; i < list.size(); i++) {
                questionContainer.getChildren().add(createQuestionCard(list.get(i), i + 1));
            }

            lblMessage.setText("Total: " + list.size() + " questions");

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error: " + e.getMessage());
        }
    }

    private VBox createQuestionCard(questionModel q, int number) {
        VBox card = new VBox(14);
        card.getStyleClass().add("question-card");
        card.setFillWidth(true);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setPrefWidth(Double.MAX_VALUE);
        card.setMinHeight(Region.USE_PREF_SIZE);

        Label lblQuestion = new Label("Q" + number + ".  " + (q.getQuestion() == null ? "" : q.getQuestion()));
        lblQuestion.getStyleClass().add("question-text");
        lblQuestion.setWrapText(true);
        lblQuestion.setMaxWidth(Double.MAX_VALUE);


        VBox questionBox = new VBox(10);
        questionBox.getStyleClass().add("question-main-card");
        questionBox.setFillWidth(true);
        questionBox.setMaxWidth(Double.MAX_VALUE);
        questionBox.setPrefWidth(Double.MAX_VALUE);
        questionBox.getChildren().add(lblQuestion);
        questionBox.setMinHeight(Region.USE_PREF_SIZE);

        Node questionImageNode = createImageNode(q.getQuestionImage(), 260, 170, true);
        if (questionImageNode != null) {
            questionBox.getChildren().add(questionImageNode);
        }

        VBox optionsBox = new VBox(12);
        optionsBox.getStyleClass().add("options-box");
        optionsBox.setFillWidth(true);
        optionsBox.setMaxWidth(Double.MAX_VALUE);
        optionsBox.setPrefWidth(Double.MAX_VALUE);

        VBox cardA = createOptionCard("A", q.getOptionA(), q.getOptionAImage(), "A".equalsIgnoreCase(q.getCorrect()));
        VBox cardB = createOptionCard("B", q.getOptionB(), q.getOptionBImage(), "B".equalsIgnoreCase(q.getCorrect()));
        VBox cardC = createOptionCard("C", q.getOptionC(), q.getOptionCImage(), "C".equalsIgnoreCase(q.getCorrect()));
        VBox cardD = createOptionCard("D", q.getOptionD(), q.getOptionDImage(), "D".equalsIgnoreCase(q.getCorrect()));

        HBox row1 = new HBox(12);
        row1.getStyleClass().add("option-row");
        row1.setFillHeight(true);
        row1.setMaxWidth(Double.MAX_VALUE);
        row1.setPrefWidth(Double.MAX_VALUE);

        HBox row2 = new HBox(12);
        row2.getStyleClass().add("option-row");
        row2.setFillHeight(true);
        row2.setMaxWidth(Double.MAX_VALUE);
        row2.setPrefWidth(Double.MAX_VALUE);

        HBox.setHgrow(cardA, Priority.ALWAYS);
        HBox.setHgrow(cardB, Priority.ALWAYS);
        HBox.setHgrow(cardC, Priority.ALWAYS);
        HBox.setHgrow(cardD, Priority.ALWAYS);

        row1.getChildren().addAll(cardA, cardB);
        row2.getChildren().addAll(cardC, cardD);

        optionsBox.getChildren().addAll(row1, row2);

        Label correctBadge = new Label("Correct Answer: " + (q.getCorrect() == null ? "-" : q.getCorrect()));
        correctBadge.getStyleClass().add("correct-badge");

        card.getChildren().addAll(questionBox, optionsBox, correctBadge);
        return card;
    }

    private VBox createOptionCard(String optionName, String optionValue, String imagePath, boolean isCorrect) {
        VBox box = new VBox(8);
        box.getStyleClass().add(isCorrect ? "option-card-correct" : "option-card");

        Label lblOption = new Label("Option " + optionName);
        lblOption.getStyleClass().add("option-label");

        Label lblValue = new Label(optionValue == null ? "" : optionValue);
        lblValue.getStyleClass().add("option-text");
        lblValue.setWrapText(true);

        box.getChildren().addAll(lblOption, lblValue);

        Node imageNode = createImageNode(imagePath, 220, 140, false);
        if (imageNode != null) {
            box.getChildren().add(imageNode);
        }

        return box;
    }

    private Node createImageNode(String imagePath, double fitWidth, double fitHeight, boolean center) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }

        try {
            Image image = loadImage(imagePath);
            if (image == null) {
                return null;
            }

            if (image.isError()) {
                return null;
            }

            ImageView imageView = new ImageView(image);
            imageView.setPreserveRatio(true);
            imageView.setFitWidth(fitWidth);
            imageView.setFitHeight(fitHeight);

            VBox wrapper = new VBox();
            wrapper.setAlignment(center ? Pos.CENTER : Pos.CENTER_LEFT);
            wrapper.getChildren().add(imageView);

            return wrapper;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private Image loadImage(String imagePath) {
        try {
            if (imagePath == null || imagePath.isBlank()) {
                return null;
            }

            String cleanPath = imagePath.trim().replace("\\", "/");

            if (cleanPath.startsWith("/")) {
                cleanPath = cleanPath.substring(1);
            }

            File file;
            if (cleanPath.startsWith("uploads/")) {
                file = new File(cleanPath);
            } else {
                file = new File("uploads/" + cleanPath);
            }

            if (!file.exists()) {
                return null;
            }

            return new Image(file.toURI().toString(), false);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @FXML
    private void onRefresh(ActionEvent e) {
        loadQuestions();
    }

    @FXML
    void goBack(ActionEvent event) {
        switchscene.change(event, "my_exams.fxml");
    }

    @FXML
    public void onDashboard(ActionEvent actionEvent) {
        switchscene.change(actionEvent, "teacher_dashboard.fxml");
    }

    @FXML
    public void onLogout(ActionEvent actionEvent) {
        TeacherSession.clear();
        switchscene.change(actionEvent, "home.fxml");
    }
}