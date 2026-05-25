package com.example.examproject.student;

import examDAO.answerDAO;
import examDAO.examDAO;
import examDAO.questionDAO;
import examDAO.resultDAO;
import examModel.answerModel;
import examModel.questionModel;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class answerSheetController {

    @FXML private VBox questionContainer;
    @FXML private Label marksLabel;
    @FXML private Label timerLabel;
    @FXML private Label lblAllAns;
    @FXML private Label lblExamTitle;
    @FXML private Label lblExamSubject;
    @FXML private Button btnSubmit;
    @FXML private HBox timerBox;

    private final List<questionModel> questions = new ArrayList<>();
    private int currentExamId;

    private Timeline countdownTimeline;
    private long remainingSeconds = 0;
    private boolean alreadySubmitted = false;
    private boolean focusGuardEnabled = true;
    private Stage examStage;

    private final examDAO edao = new examDAO();
    private final questionDAO qdao = new questionDAO();

    @FXML
    public void initialize() {
        timerLabel.setText("⏰ 00m 00s");
        lblAllAns.setText("");
        setNormalTimerStyle();

        Platform.runLater(this::setupFocusAutoSubmit);

    }

    public void setCurrentExamId(int examId) {
        this.currentExamId = examId;

        if (!edao.isExamAvailable(examId)) {
            showClosedExam();
            return;
        }

        loadQuestionsFromDB();
        startCountdown();
    }


    private void setupFocusAutoSubmit() {
        if (btnSubmit == null || btnSubmit.getScene() == null) return;

        examStage = (Stage) btnSubmit.getScene().getWindow();
        if (examStage == null) return;

        //auto submit when change window
        examStage.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (!isFocused && focusGuardEnabled && !alreadySubmitted) {
                lblAllAns.setStyle("-fx-text-fill: red;");
                lblAllAns.setText("You left the exam. Exam auto submitted.");
                finalizeSubmission(true);
            }
        });

        //auto submit when minimize
        examStage.iconifiedProperty().addListener((obs, oldVal, iconified) -> {
            if (iconified && focusGuardEnabled && !alreadySubmitted) {
                lblAllAns.setStyle("-fx-text-fill: red;");
                lblAllAns.setText("Exam minimized. Auto submitted.");
                finalizeSubmission(true);
            }
        });

        examStage.fullScreenProperty().addListener((obs, oldVal, fullScreen) -> {
            if (!fullScreen && focusGuardEnabled && !alreadySubmitted) {
                lblAllAns.setStyle("-fx-text-fill: red;");
                lblAllAns.setText("Full screen exited. Exam auto submitted.");
                finalizeSubmission(true);
            }
        });
    }

    private void showClosedExam() {
        lblAllAns.setStyle("-fx-text-fill: red;");
        lblAllAns.setText("This exam is no longer available. Time is over.");

        questionContainer.getChildren().clear();
        marksLabel.setText("Total Marks: 0");
        timerLabel.setText("⏰ Expired");
        lblExamTitle.setText("Exam closed");
        lblExamSubject.setText("");
        setExpiredTimerStyle();

        btnSubmit.setDisable(true);
        btnSubmit.setVisible(false);
        btnSubmit.setManaged(false);
    }

    private void loadQuestionsFromDB() {
        questions.clear();

        try {
            btnSubmit.setVisible(false);
            btnSubmit.setManaged(false);

            List<questionModel> list = qdao.getByExamId(currentExamId);
            Collections.shuffle(list, new Random(StudentSession.getStudentId()));//Question shuffle
            questions.addAll(list);

            String examTitle = qdao.getExamTitleById(currentExamId);
            lblExamTitle.setText("Exam Title : " + examTitle);

            String subjectName = qdao.getExamSubjectById(currentExamId);
            lblExamSubject.setText("Subject : " + subjectName);

            for (questionModel q : questions) {
                q.group = new ToggleGroup();
                q.feedbackLabel = new Label();
                q.correctLabel = new Label();
                q.feedbackBox = new VBox(4);
            }

            btnSubmit.setVisible(true);
            btnSubmit.setManaged(true);
            btnSubmit.setDisable(false);
            btnSubmit.setText("Submit Exam");

        } catch (Exception e) {
            e.printStackTrace();
            lblAllAns.setStyle("-fx-text-fill: red;");
            lblAllAns.setText("Error loading questions.");
        }

        marksLabel.setText("Total Marks: " + questions.size() + " marks");// 1 question=1 mark
        renderQuestions();
    }

    //countdown
    private void startCountdown() {
        remainingSeconds = edao.getRemainingSeconds(currentExamId);

        setNormalTimerStyle();
        updateTimerLabel();
        if (remainingSeconds <= 0) {
            timerLabel.setText("⏰ Expired");
            setExpiredTimerStyle();
            autoSubmitWhenTimeUp();
            return;
        }

        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }

        //auto submit when time up
        countdownTimeline = new Timeline(
                new KeyFrame(Duration.seconds(1), event -> { //count 1s by 1s
                    remainingSeconds--;
                    updateTimerLabel();

                    if (remainingSeconds <= 0) {
                        countdownTimeline.stop();
                        timerLabel.setText("⏰ Expired");
                        setExpiredTimerStyle();
                        autoSubmitWhenTimeUp();
                    }
                })
        );

        countdownTimeline.setCycleCount(Timeline.INDEFINITE);
        countdownTimeline.play();
    }

    private void updateTimerLabel() {
        long minutes = remainingSeconds / 60;
        long seconds = remainingSeconds % 60;
        timerLabel.setText(String.format("⏰ %02dm %02ds", minutes, seconds));
    }

    private void setExpiredTimerStyle() {
        timerBox.getStyleClass().remove("timerChip");
        if (!timerBox.getStyleClass().contains("timerChipExpired")) {
            timerBox.getStyleClass().add("timerChipExpired");
        }

        timerLabel.getStyleClass().remove("timer");
        if (!timerLabel.getStyleClass().contains("timerExpired")) {
            timerLabel.getStyleClass().add("timerExpired");
        }
    }

    private void setNormalTimerStyle() {
        timerBox.getStyleClass().remove("timerChipExpired");
        if (!timerBox.getStyleClass().contains("timerChip")) {
            timerBox.getStyleClass().add("timerChip");
        }

        timerLabel.getStyleClass().remove("timerExpired");
        if (!timerLabel.getStyleClass().contains("timer")) {
            timerLabel.getStyleClass().add("timer");
        }
    }

    private void autoSubmitWhenTimeUp() {
        if (alreadySubmitted) return;
        finalizeSubmission(false);
    }

    private String correctText(questionModel q) {
        String c = q.getCorrect();

        if (c == null) return "";

        c = c.trim().toUpperCase();

        switch (c) {
            case "A":
                return q.getOptionA();
            case "B":
                return q.getOptionB();
            case "C":
                return q.getOptionC();
            case "D":
                return q.getOptionD();
            default:
                return q.getCorrect();
        }
    }

    private void renderQuestions() {
        questionContainer.getChildren().clear();

        int no = 1;

        for (questionModel q : questions) {
            VBox card = new VBox(14);
            card.getStyleClass().add("qCard");
            card.setFillWidth(true);

            Label title = new Label("Q" + no + ". " + (q.getQuestion() == null ? "" : q.getQuestion()));
            title.getStyleClass().add("qTitle");
            title.setWrapText(true);
            title.setMaxWidth(Double.MAX_VALUE);

            VBox questionBox = new VBox(12);
            questionBox.getStyleClass().add("questionBox");
            questionBox.getChildren().add(title);

            //question image
            Node questionImageNode = createImageNode(q.getQuestionImage(), 280, 180, "questionImage");
            if (questionImageNode != null) {
                questionBox.getChildren().add(questionImageNode);
            }

            VBox optionsBox = new VBox(12);
            optionsBox.getStyleClass().add("optionBox");

            VBox optionA = createAnswerOption(q, "A", q.getOptionA(), q.getOptionAImage());
            VBox optionB = createAnswerOption(q, "B", q.getOptionB(), q.getOptionBImage());
            VBox optionC = createAnswerOption(q, "C", q.getOptionC(), q.getOptionCImage());
            VBox optionD = createAnswerOption(q, "D", q.getOptionD(), q.getOptionDImage());

            HBox row1 = new HBox(10);
            row1.getStyleClass().add("optionRow");
            row1.setAlignment(Pos.TOP_LEFT);
            row1.setFillHeight(true);
            row1.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(optionA, Priority.ALWAYS);
            HBox.setHgrow(optionB, Priority.ALWAYS);

            optionA.setMaxWidth(Double.MAX_VALUE);
            optionB.setMaxWidth(Double.MAX_VALUE);

            row1.getChildren().setAll(optionA, optionB);

            HBox row2 = new HBox(10);
            row2.getStyleClass().add("optionRow");
            row2.setAlignment(Pos.TOP_LEFT);
            row2.setFillHeight(true);
            row2.setMaxWidth(Double.MAX_VALUE);

            HBox.setHgrow(optionC, Priority.ALWAYS);
            HBox.setHgrow(optionD, Priority.ALWAYS);

            optionC.setMaxWidth(Double.MAX_VALUE);
            optionD.setMaxWidth(Double.MAX_VALUE);

            row2.getChildren().setAll(optionC, optionD);

            optionsBox.getChildren().setAll(row1, row2);

            q.correctLabel.setText("Correct Answer: " + correctText(q));
            q.correctLabel.getStyleClass().add("correctAnswerLabel");
            q.correctLabel.setVisible(false);
            q.correctLabel.setManaged(false);

            q.feedbackLabel.setVisible(false);
            q.feedbackLabel.setManaged(false);

            q.feedbackBox.getChildren().clear();
            q.feedbackBox.getChildren().addAll(q.feedbackLabel, q.correctLabel);
            q.feedbackBox.getStyleClass().add("feedbackBox");

            card.getChildren().addAll(questionBox, optionsBox, q.feedbackBox);
            questionContainer.getChildren().add(card);

            no++;
        }
    }

    private VBox createAnswerOption(questionModel q, String key, String optionText, String optionImagePath) {

        VBox box = new VBox();
        box.getStyleClass().add("optionCard");
        box.setFillWidth(true);
        box.setMaxWidth(Double.MAX_VALUE);

        RadioButton rb = new RadioButton();
        rb.setToggleGroup(q.group);
        rb.setUserData(key);
        rb.getStyleClass().add("answerOption");
        rb.setMaxWidth(Double.MAX_VALUE);

        Label text = new Label(optionText == null ? "" : optionText);
        text.getStyleClass().add("optionText");
        text.setWrapText(true);
        text.setMaxWidth(Double.MAX_VALUE);

        VBox content = new VBox(4);
        content.getStyleClass().add("optionContent");
        content.setFillWidth(true);
        content.setMaxWidth(Double.MAX_VALUE);
        content.getChildren().add(text);

        Node imageNode = createImageNode(optionImagePath, 140, 100, "optionImage");
        if (imageNode != null) {
            content.getChildren().add(imageNode);
        }

        rb.setGraphic(content);
        rb.setText("");

        box.getChildren().setAll(rb);

        return box;
    }

    private Node createImageNode(String imagePath, double fitWidth, double fitHeight, String styleClass) {
        if (imagePath == null || imagePath.isBlank()) {
            return null;
        }

        try {
            Image image = loadImage(imagePath);
            if (image == null || image.isError()) {
                return null;
            }

            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(fitWidth);
            imageView.setFitHeight(fitHeight);
            imageView.setPreserveRatio(true);
            imageView.getStyleClass().add(styleClass);

            VBox wrapper = new VBox(imageView);
            wrapper.setAlignment(Pos.CENTER);
            wrapper.setMaxWidth(Double.MAX_VALUE);

            return wrapper;

        } catch (Exception e) {
            return null;
        }
    }

    //image path
    private Image loadImage(String imagePath) {
        try {
            File file = new File(imagePath);
            if (file.exists()) {
                return new Image(file.toURI().toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    @FXML
    private void submitExam() {
        if (alreadySubmitted) return;

        if (!edao.isExamAvailable(currentExamId)) {
            lblAllAns.setStyle("-fx-text-fill: red;");
            lblAllAns.setText("Time is over. This exam can no longer be submitted.");

            btnSubmit.setDisable(true);
            btnSubmit.setVisible(false);
            btnSubmit.setManaged(false);
            return;
        }

        int unansweredCount = 0;

        for (questionModel q : questions) {
            if (q.group.getSelectedToggle() == null) {
                unansweredCount++;
            }
        }

        //check whether unanswered question exists
        if (unansweredCount > 0) {
            lblAllAns.setStyle("-fx-text-fill: red;");
            lblAllAns.setText("Please answer all questions. Remaining: " + unansweredCount);
            return;
        }

        finalizeSubmission(false);
    }

    private synchronized void finalizeSubmission(boolean isAutoSubmit) {
        if (alreadySubmitted) return;
        alreadySubmitted = true;
        focusGuardEnabled = false;

        if (countdownTimeline != null) {
            countdownTimeline.stop();
        }

        int examId = currentExamId;
        int studentId = StudentSession.getStudentId();

        btnSubmit.setDisable(true);
        btnSubmit.setText("Submitted");
        btnSubmit.setVisible(false);
        btnSubmit.setManaged(false);

        int correctCount = 0;
        int wrongCount = 0;

        List<answerModel> answersToSave = new ArrayList<>();

        for (questionModel q : questions) {
            Toggle selected = q.group.getSelectedToggle();
            String correctAnsText = correctText(q);
            String selectedOption = "";

            q.feedbackLabel.getStyleClass().removeAll("feedbackCorrect", "feedbackWrong");

            if (selected != null) {
                RadioButton selectedRB = (RadioButton) selected;

                String selectedKey = selectedRB.getUserData() == null ? "" : selectedRB.getUserData().toString().trim().toUpperCase();

                selectedOption = selectedKey;

                String correctKey = q.getCorrect() == null ? "" : q.getCorrect().trim().toUpperCase();

                if (selectedKey.equals(correctKey)) {
                    correctCount++;
                    q.feedbackLabel.setText("Correct");
                    q.feedbackLabel.getStyleClass().add("feedbackCorrect");

                    selectedRB.getStyleClass().removeAll("optionWrong", "optionCorrect");
                    selectedRB.getStyleClass().add("optionCorrect");

                    q.correctLabel.setVisible(false);
                    q.correctLabel.setManaged(false);
                } else {
                    wrongCount++;
                    q.feedbackLabel.setText("Wrong");
                    q.feedbackLabel.getStyleClass().add("feedbackWrong");

                    selectedRB.getStyleClass().removeAll("optionWrong", "optionCorrect");
                    selectedRB.getStyleClass().add("optionWrong");

                    q.correctLabel.setText("Correct Answer: " + correctAnsText);
                    q.correctLabel.setVisible(true);
                    q.correctLabel.setManaged(true);
                }
            } else {
                wrongCount++;
                selectedOption = "";

                if (isAutoSubmit) {
                    q.feedbackLabel.setText("Auto Submitted");
                } else {
                    q.feedbackLabel.setText("Not Answered");
                }

                q.feedbackLabel.getStyleClass().add("feedbackWrong");

                q.correctLabel.setText("Correct Answer: " + correctAnsText);
                q.correctLabel.setVisible(true);
                q.correctLabel.setManaged(true);
            }

            q.feedbackLabel.setVisible(true);
            q.feedbackLabel.setManaged(true);

            for (Toggle toggle : q.group.getToggles()) {
                RadioButton rb = (RadioButton) toggle;
                rb.setDisable(true);
            }

            answerModel answer = new answerModel(examId, studentId, q.getId(), selectedOption);
            answersToSave.add(answer);
        }

        try {
            answerDAO aDao = new answerDAO();
            resultDAO rDao = new resultDAO();

            boolean answerSaved = aDao.insertAnswer(examId, studentId, answersToSave);
            boolean resultSaved = rDao.insertResult(examId, studentId, correctCount);

            if (answerSaved && resultSaved) {
                lblAllAns.setText("");

                if (isAutoSubmit) {
                    lblAllAns.setStyle("-fx-text-fill: red;");
                    lblAllAns.setText("You left the exam page. Exam auto submitted.");
                } else {
                    lblAllAns.setText("");
                }

                int finalCorrect = correctCount;
                int finalWrong = wrongCount;

                //show pop up when submit
                if (!isAutoSubmit) {
                    Platform.runLater(() ->
                            handleOpenPopup("score.fxml", finalCorrect, finalCorrect, finalWrong)
                    );
                }

            } else {
                alreadySubmitted = false;
                btnSubmit.setDisable(false);
                btnSubmit.setText("Submit Exam");
                btnSubmit.setVisible(true);
                btnSubmit.setManaged(true);
                lblAllAns.setStyle("-fx-text-fill: red;");
                lblAllAns.setText("Submit failed.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            alreadySubmitted = false;
            btnSubmit.setDisable(false);
            btnSubmit.setText("Submit Exam");
            btnSubmit.setVisible(true);
            btnSubmit.setManaged(true);
            lblAllAns.setStyle("-fx-text-fill: red;");
            lblAllAns.setText("Submit failed.");
        }
    }

    public void handleOpenPopup(String fxmlFile, int mark, int correct, int wrong) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/examproject/" + fxmlFile));
            Parent root = loader.load();

            scoreController controller = loader.getController();
            controller.setResult(mark, correct, wrong);

            Stage popupStage = new Stage();
            popupStage.setTitle("Online Exam System");
            popupStage.setScene(new Scene(root));
            popupStage.initModality(Modality.APPLICATION_MODAL);

            Stage mainStage = (Stage) btnSubmit.getScene().getWindow();
            popupStage.initOwner(mainStage);

            popupStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            lblAllAns.setStyle("-fx-text-fill: red;");
            lblAllAns.setText("Popup failed to open.");
        }
    }

}
