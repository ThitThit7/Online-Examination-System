package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.examDAO;
import examDAO.resultDAO;
import examDAO.questionDAO;
import examModel.questionModel;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.util.List;

public class viewQuestionController {

    @FXML
    private Label lblExamInfo;

    @FXML
    private Label lblMessage;

    @FXML
    private VBox questionCardContainer;

    @FXML
    private ScrollPane scrollPane;

    private final questionDAO questionDAO = new questionDAO();
    private final examDAO examDAO = new examDAO();
    private final resultDAO resultDAO = new resultDAO();

    private int examId;
    private String examName;

    private double lastScrollValue = 0.0;

    public void setExamInfo(int examId, String examName) {
        this.examId = examId;
        this.examName = examName;
        lblExamInfo.setText("Exam: " + examName);
        loadQuestions();
    }

    private void loadQuestions() {
        try {
            int teacherId = TeacherSession.getTeacherId();

            List<questionModel> list;

            if (examId > 0) {
                list = questionDAO.getQuestionByExamIdAndTeacher(examId, teacherId);

                if (list.isEmpty()) {
                    lblMessage.setStyle("-fx-text-fill: #b91c1c;");
                    lblMessage.setText("No access or no questions for this exam.");
                }
            } else {
                lblMessage.setStyle("-fx-text-fill: #b91c1c;");
                lblMessage.setText("Please select an exam from exams.");

                if (questionCardContainer != null) {
                    questionCardContainer.getChildren().clear();
                    questionCardContainer.getChildren().add(createEmptyCard());
                }
                return;
            }

            ObservableList<questionModel> data = FXCollections.observableArrayList(list);
            renderQuestionCards(data);

            lblMessage.setStyle("-fx-text-fill: #991b1b;");
            lblMessage.setText("Total: " + data.size() + " questions");

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setStyle("-fx-text-fill: red;");
            lblMessage.setText("Error: " + e.getMessage());
        }
    }

    private void renderQuestionCards(List<questionModel> list) {
        if (questionCardContainer == null) return;

        questionCardContainer.getChildren().clear();

        if (list == null || list.isEmpty()) {
            questionCardContainer.getChildren().add(createEmptyCard());
            return;
        }

        for (questionModel q : list) {
            questionCardContainer.getChildren().add(createQuestionCard(q));
        }
    }

    private VBox createQuestionCard(questionModel q) {
        VBox card = new VBox(16);
        card.getStyleClass().add("question-card");

        Label lblNo = new Label("Q" + q.getNo());
        lblNo.getStyleClass().add("question-no");

        VBox questionPane = createEditableTextArea(q.getQuestion(), "question-text");
        VBox questionImagePane = createEditableQuestionImageField(q.getQuestionImage());

        VBox optionAPane = createEditableOptionField("A", q.getOptionA(), q.getOptionAImage());
        VBox optionBPane = createEditableOptionField("B", q.getOptionB(), q.getOptionBImage());
        VBox optionCPane = createEditableOptionField("C", q.getOptionC(), q.getOptionCImage());
        VBox optionDPane = createEditableOptionField("D", q.getOptionD(), q.getOptionDImage());

        VBox correctPane = createEditableCorrectField(q.getCorrect());

        Button btnUpdate = new Button("Update");
        btnUpdate.getStyleClass().addAll("card-action-btn", "update-card-btn");

        Button btnDelete = new Button("Delete");
        btnDelete.getStyleClass().addAll("card-action-btn", "delete-card-btn");

        Button btnSave = new Button("✔️ Save");
        btnSave.getStyleClass().addAll("card-action-btn", "save-card-btn");
        btnSave.setVisible(false);
        btnSave.setManaged(false);

        Button btnCancel = new Button("✖️ Cancel");
        btnCancel.getStyleClass().addAll("card-action-btn", "cancel-action-btn");
        btnCancel.setVisible(false);
        btnCancel.setManaged(false);

        VBox questionSection = new VBox(12);
        questionSection.getStyleClass().add("question-section");
        questionSection.getChildren().addAll(lblNo, questionPane, questionImagePane);

        VBox optionASection = createOptionSection(optionAPane, hasImage(q.getOptionAImage()));
        VBox optionBSection = createOptionSection(optionBPane, hasImage(q.getOptionBImage()));
        VBox optionCSection = createOptionSection(optionCPane, hasImage(q.getOptionCImage()));
        VBox optionDSection = createOptionSection(optionDPane, hasImage(q.getOptionDImage()));

        HBox optionRowAB = new HBox(16, optionASection, optionBSection);
        optionRowAB.getStyleClass().add("option-row");
        optionRowAB.setAlignment(Pos.TOP_LEFT);

        HBox optionRowCD = new HBox(16, optionCSection, optionDSection);
        optionRowCD.getStyleClass().add("option-row");
        optionRowCD.setAlignment(Pos.TOP_LEFT);

        HBox actionBox = new HBox(10, btnUpdate, btnDelete, btnSave, btnCancel);
        actionBox.setAlignment(Pos.CENTER_LEFT);

        VBox bottomBox = new VBox(12, correctPane, actionBox);
        bottomBox.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
                questionSection,
                optionRowAB,
                optionRowCD,
                bottomBox
        );

        // initial question image behavior
        if (!hasImage(q.getQuestionImage())) {
            questionImagePane.setVisible(false);
            questionImagePane.setManaged(false);
        }

        btnUpdate.setOnAction(e -> {
            lastScrollValue = scrollPane == null ? 0.0 : scrollPane.getVvalue();

            hideOtherQuestionCards(card);

            if (!questionSection.getChildren().contains(questionImagePane)) {
                questionSection.getChildren().add(questionImagePane);
            }

            questionImagePane.setVisible(true);
            questionImagePane.setManaged(true);

            setEditMode(questionPane, true);
            setEditMode(questionImagePane, true);

            setEditMode(optionAPane, true);
            setEditMode(optionBPane, true);
            setEditMode(optionCPane, true);
            setEditMode(optionDPane, true);

            setEditMode(correctPane, true);
            correctPane.setVisible(true);
            correctPane.setManaged(true);

            // edit mode height
            setOptionSectionHeight(optionASection, true, q.getOptionAImage());
            setOptionSectionHeight(optionBSection, true, q.getOptionBImage());
            setOptionSectionHeight(optionCSection, true, q.getOptionCImage());
            setOptionSectionHeight(optionDSection, true, q.getOptionDImage());

            btnUpdate.setVisible(false);
            btnUpdate.setManaged(false);
            btnDelete.setVisible(false);
            btnDelete.setManaged(false);

            btnSave.setVisible(true);
            btnSave.setManaged(true);
            btnCancel.setVisible(true);
            btnCancel.setManaged(true);

            focusFirstField(questionPane);
        });

        btnCancel.setOnAction(e -> {
            resetEditableTextArea(questionPane, q.getQuestion());
            resetEditableImageField(questionImagePane, q.getQuestionImage());

            resetEditableOptionField(optionAPane, q.getOptionA(), q.getOptionAImage());
            resetEditableOptionField(optionBPane, q.getOptionB(), q.getOptionBImage());
            resetEditableOptionField(optionCPane, q.getOptionC(), q.getOptionCImage());
            resetEditableOptionField(optionDPane, q.getOptionD(), q.getOptionDImage());

            resetEditableCorrectField(correctPane, q.getCorrect());

            setEditMode(questionPane, false);
            setEditMode(questionImagePane, false);

            setEditMode(optionAPane, false);
            setEditMode(optionBPane, false);
            setEditMode(optionCPane, false);
            setEditMode(optionDPane, false);

            setEditMode(correctPane, false);

            if (!hasImage(q.getQuestionImage())) {
                questionImagePane.setVisible(false);
                questionImagePane.setManaged(false);
            }

            setOptionSectionHeight(optionASection, false, q.getOptionAImage());
            setOptionSectionHeight(optionBSection, false, q.getOptionBImage());
            setOptionSectionHeight(optionCSection, false, q.getOptionCImage());
            setOptionSectionHeight(optionDSection, false, q.getOptionDImage());

            btnUpdate.setVisible(true);
            btnUpdate.setManaged(true);
            btnDelete.setVisible(true);
            btnDelete.setManaged(true);

            btnSave.setVisible(false);
            btnSave.setManaged(false);
            btnCancel.setVisible(false);
            btnCancel.setManaged(false);

            showAllQuestionCards();

            Platform.runLater(() -> {
                if (scrollPane != null) {
                    scrollPane.setVvalue(lastScrollValue);
                }
            });
        });

        btnSave.setOnAction(e -> {
            try {
                double currentScroll = scrollPane == null ? 0.0 : scrollPane.getVvalue();

                String newQuestion = getTextAreaValue(questionPane).trim();
                String newQuestionImage = getImageFieldValue(questionImagePane).trim();

                String newA = getOptionTextValue(optionAPane).trim();
                String newAImage = getOptionImageValue(optionAPane).trim();

                String newB = getOptionTextValue(optionBPane).trim();
                String newBImage = getOptionImageValue(optionBPane).trim();

                String newC = getOptionTextValue(optionCPane).trim();
                String newCImage = getOptionImageValue(optionCPane).trim();

                String newD = getOptionTextValue(optionDPane).trim();
                String newDImage = getOptionImageValue(optionDPane).trim();

                String newCorrect = getCorrectFieldValue(correctPane).trim().toUpperCase();

                if (newQuestion.isEmpty() || newA.isEmpty() || newB.isEmpty() ||
                newC.isEmpty() || newD.isEmpty() || newCorrect.isEmpty()) {
                    lblMessage.setStyle("-fx-text-fill: red;");
                    lblMessage.setText("All fields are required.");
                    return;
                }

                if (!newCorrect.matches("[ABCD]")) {
                    lblMessage.setStyle("-fx-text-fill: red;");
                    lblMessage.setText("Correct answer must be A, B, C, or D.");
                    return;
                }

                boolean ok = questionDAO.updateInline(
                        q.getId(),
                        newQuestion,
                        newQuestionImage,
                        newA,
                        newAImage,
                        newB,
                        newBImage,
                        newC,
                        newCImage,
                        newD,
                        newDImage,
                        newCorrect
                );

                if (ok) {
                    resultDAO.recalculateExamResult(examId);

                    q.setQuestion(newQuestion);
                    q.setQuestionImage(newQuestionImage);

                    q.setOptionA(newA);
                    q.setOptionAImage(newAImage);

                    q.setOptionB(newB);
                    q.setOptionBImage(newBImage);

                    q.setOptionC(newC);
                    q.setOptionCImage(newCImage);

                    q.setOptionD(newD);
                    q.setOptionDImage(newDImage);

                    q.setCorrect(newCorrect);

                    lblMessage.setStyle("-fx-text-fill: green;");
                    lblMessage.setText("Question updated successfully.");

                    double savedScroll = currentScroll;

                    loadQuestions();

                    Platform.runLater(() -> {
                        Platform.runLater(() -> {
                            if (scrollPane != null) {
                                scrollPane.layout();
                                scrollPane.setVvalue(savedScroll);
                            }
                        });
                    });
                } else {
                    lblMessage.setStyle("-fx-text-fill: red;");
                    lblMessage.setText("Update failed.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                lblMessage.setStyle("-fx-text-fill: red;");
                lblMessage.setText("Update error!");
            }
        });

        btnDelete.setOnAction(e -> {
            e.consume();

            if (!switchscene.confirmDelete(questionCardContainer, "Delete Question: " + q.getNo())) {
                return;
            }

            try {
                boolean ok = questionDAO.delete(q.getId());

                if (ok) {
                    loadQuestions();
                    lblMessage.setStyle("-fx-text-fill: green;");
                    lblMessage.setText("Question deleted successfully.");
                } else {
                    lblMessage.setStyle("-fx-text-fill: red;");
                    lblMessage.setText("Delete failed!");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                lblMessage.setStyle("-fx-text-fill: red;");
                lblMessage.setText("Delete error!");
            }
        });

        return card;
    }

    private VBox createOptionSection(VBox optionPane, boolean hasImage) {
        VBox section = new VBox(10);
        section.getStyleClass().add("option-section");
        section.getChildren().add(optionPane);

        setOptionSectionHeight(section, false, hasImage ? "has" : "");
        return section;
    }

    //update page option height
    private void setOptionSectionHeight(VBox section, boolean editing, String imagePath) {
        boolean hasImg = hasImage(imagePath);

        if (editing) {
            section.setPrefHeight(hasImg ? 270 : 190);
            section.setMinHeight(Region.USE_PREF_SIZE);
        } else {
            section.setPrefHeight(hasImg ? 170 : 95);
            section.setMinHeight(Region.USE_PREF_SIZE);
        }
    }

    private void hideOtherQuestionCards(VBox currentCard) {
        for (Node node : questionCardContainer.getChildren()) {
            if (node != currentCard) {
                node.setVisible(false);
                node.setManaged(false);
            }
        }
    }

    private void showAllQuestionCards() {
        for (Node node : questionCardContainer.getChildren()) {
            node.setVisible(true);
            node.setManaged(true);
        }
    }

    //update question field
    private VBox createEditableTextArea(String value, String labelStyleClass) {
        VBox container = new VBox(6);
        container.setMaxWidth(Double.MAX_VALUE);

        Label label = new Label(value == null ? "-" : value);
        label.getStyleClass().add(labelStyleClass);
        label.setWrapText(true);
        label.setUserData("view");

        TextArea textArea = new TextArea(value == null ? "" : value);
        textArea.setWrapText(true);
        textArea.setPrefRowCount(3);
        textArea.getStyleClass().add("inline-textarea");
        textArea.setUserData("edit");
        textArea.setVisible(false);
        textArea.setManaged(false);

        container.getChildren().addAll(label, textArea);
        return container;
    }

    // update question image field
    private VBox createEditableQuestionImageField(String imagePath) {
        VBox container = new VBox(6);
        container.setMaxWidth(Double.MAX_VALUE);

        VBox viewBox = new VBox(6);
        viewBox.setAlignment(Pos.CENTER);
        viewBox.setUserData("view");

        Node previewNode = createImagePreviewNode(imagePath, true);
        if (previewNode != null) {
            viewBox.getChildren().add(previewNode);
        }

        VBox editBox = new VBox(8);
        editBox.setUserData("edit");
        editBox.setVisible(false);
        editBox.setManaged(false);

        TextField txtPath = new TextField(imagePath == null ? "" : imagePath);
        txtPath.getStyleClass().add("inline-textfield");
        txtPath.setPromptText("Image path");

        Button btnChoose = new Button("\uD83D\uDCC1 Choose");
        btnChoose.getStyleClass().add("choose-image-btn");

        Button btnRemove = new Button("\uD83D\uDDD1 Remove");
        btnRemove.getStyleClass().add("remove-image-btn");

        HBox pathRow = new HBox(8, txtPath, btnChoose, btnRemove);
        pathRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(txtPath, Priority.ALWAYS);

        ImageView editPreview = new ImageView();
        editPreview.setFitWidth(200);
        editPreview.setFitHeight(100);
        editPreview.setPreserveRatio(true);
        editPreview.getStyleClass().add("question-image-preview");

        VBox previewWrap = new VBox(editPreview);
        previewWrap.setAlignment(Pos.CENTER);
        previewWrap.setMaxWidth(Double.MAX_VALUE);

        loadImageToPreview(editPreview, imagePath);

        btnChoose.setOnAction(e -> {
            File selected = chooseImageFile();
            if (selected != null) {
                txtPath.setText(selected.getAbsolutePath());
                editPreview.setImage(new Image(selected.toURI().toString()));
            }
        });

        btnRemove.setOnAction(e -> {
            txtPath.clear();
            editPreview.setImage(null);
        });

        editBox.getChildren().addAll(pathRow, previewWrap);

        container.getChildren().addAll(viewBox, editBox);
        return container;
    }

    private VBox createEditableOptionField(String optionKey, String optionValue, String imagePath) {
        VBox container = new VBox(6);
        container.setMaxWidth(Double.MAX_VALUE);

        container.setPrefWidth(448);
        container.setMinWidth(448);
        container.setMaxWidth(448);

        VBox viewBox = new VBox(8);
        viewBox.getStyleClass().add("option-box");
        viewBox.setUserData("view");

        Label lblKey = new Label("Option " + optionKey);
        lblKey.getStyleClass().add("option-label");

        Label lblText = new Label(optionValue == null ? "" : optionValue);
        lblText.getStyleClass().add("option-text");
        lblText.setWrapText(true);

        viewBox.getChildren().addAll(lblKey, lblText);

        Node previewNode = createImagePreviewNode(imagePath, false);
        if (previewNode != null) {
            viewBox.getChildren().add(previewNode);
        }

        VBox editBox = new VBox(8);
        editBox.getStyleClass().add("option-box");
        editBox.setUserData("edit");
        editBox.setVisible(false);
        editBox.setManaged(false);

        Label editLblKey = new Label("Option " + optionKey);
        editLblKey.getStyleClass().add("option-label");

        TextField textField = new TextField(optionValue == null ? "" : optionValue);
        textField.getStyleClass().add("inline-textfield");
        textField.setMaxWidth(Double.MAX_VALUE);

        Label imgLabel = new Label("Option " + optionKey + " Image");
        imgLabel.getStyleClass().add("image-section-label");

        TextField imageField = new TextField(imagePath == null ? "" : imagePath);
        imageField.getStyleClass().add("inline-textfield");
        imageField.setPromptText("Image path");

        Button btnChoose = new Button("\uD83D\uDCC1Choose");
        btnChoose.getStyleClass().add("choose-image-btn");

        Button btnRemove = new Button("\uD83D\uDDD1Remove");
        btnRemove.getStyleClass().add("remove-image-btn");

        HBox pathRow = new HBox(8, imageField, btnChoose, btnRemove);
        pathRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(imageField, Priority.ALWAYS);

        ImageView editPreview = new ImageView();
        editPreview.setFitWidth(140);
        editPreview.setFitHeight(100);
        editPreview.setPreserveRatio(true);
        editPreview.getStyleClass().add("question-image-preview");

        loadImageToPreview(editPreview, imagePath);

        btnChoose.setOnAction(e -> {
            File selected = chooseImageFile();
            if (selected != null) {
                imageField.setText(selected.getAbsolutePath());
                editPreview.setImage(new Image(selected.toURI().toString()));
            }
        });

        btnRemove.setOnAction(e -> {
            imageField.clear();
            editPreview.setImage(null);
        });

        editBox.getChildren().addAll(
                editLblKey,
                textField,
                imgLabel,
                pathRow,
                editPreview
        );

        container.getChildren().addAll(viewBox, editBox);
        return container;
    }

    private VBox createEditableCorrectField(String correct) {
        VBox container = new VBox(6);
        container.setMaxWidth(Double.MAX_VALUE);

        Label badge = new Label("Correct Answer: " + (correct == null ? "-" : correct));
        badge.getStyleClass().add("correct-badge");
        badge.setUserData("view");

        VBox editBox = new VBox(6);
        editBox.setUserData("edit");
        editBox.setVisible(false);
        editBox.setManaged(false);

        Label lbl = new Label("Correct Option");
        lbl.getStyleClass().add("option-label");

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("A", "B", "C", "D");
        combo.setValue(correct == null || correct.isBlank() ? "A" : correct.toUpperCase());
        combo.getStyleClass().add("inline-combo");
        combo.setPrefWidth(180);

        editBox.getChildren().addAll(lbl, combo);

        container.getChildren().addAll(badge, editBox);
        return container;
    }

    private Node createImagePreviewNode(String imagePath, boolean center) {
        if (!hasImage(imagePath)) {
            return null;
        }

        try {
            Image image = loadImage(imagePath);
            if (image == null) return null;

            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(200);
            imageView.setFitHeight(150);
            imageView.setPreserveRatio(true);
            imageView.getStyleClass().add("question-image-preview");

            VBox wrapper = new VBox(imageView);
            wrapper.setAlignment(Pos.TOP_LEFT);
            wrapper.setMinHeight(130);
            wrapper.setPrefHeight(130);

            return wrapper;

        } catch (Exception e) {
            return null;
        }
    }

    private Image loadImage(String imagePath) {
        try {
            if (!hasImage(imagePath)) return null;

            File file = new File(imagePath);
            if (file.exists()) {
                return new Image(file.toURI().toString(), 240, 170, true, true);
            }

            File resFile = new File("src/main/resources/com/example/examproject/" + imagePath);
            if (resFile.exists()) {
                return new Image(resFile.toURI().toString(), 240, 170, true, true);
            }

            URL url = getClass().getResource("/com/example/examproject/" + imagePath);
            if (url != null) {
                return new Image(url.toExternalForm(), 240, 170, true, true);
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private boolean loadImageToPreview(ImageView imageView, String imagePath) {
        Image image = loadImage(imagePath);
        imageView.setImage(image);
        return image != null;
    }

    private boolean hasImage(String imagePath) {

        return imagePath != null && !imagePath.isBlank();
    }

    //choose file for update
    private File chooseImageFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        Stage stage = (Stage) questionCardContainer.getScene().getWindow();
        return chooser.showOpenDialog(stage);
    }

    private VBox createEmptyCard() {
        VBox box = new VBox(8);
        box.getStyleClass().add("empty-card");
        box.setAlignment(Pos.CENTER);

        Label title = new Label("No Questions Yet");
        title.getStyleClass().add("empty-title");

        Label sub = new Label("This exam does not have any questions right now.");
        sub.getStyleClass().add("empty-subtitle");

        box.getChildren().addAll(title, sub);
        return box;
    }

    private void setEditMode(VBox pane, boolean editing) {
        for (Node node : pane.getChildren()) {
            Object tag = node.getUserData();

            if ("view".equals(tag)) {
                node.setVisible(!editing);
                node.setManaged(!editing);
            } else if ("edit".equals(tag)) {
                node.setVisible(editing);
                node.setManaged(editing);
            }
        }
    }

    private void resetEditableTextArea(VBox pane, String value) {
        Label label = null;
        TextArea textArea = null;

        for (Node node : pane.getChildren()) {
            if ("view".equals(node.getUserData())) {
                label = (Label) node;
            } else if ("edit".equals(node.getUserData())) {
                textArea = (TextArea) node;
            }
        }

        if (label != null) {
            label.setText(value == null ? "-" : value);
        }

        if (textArea != null) {
            textArea.setText(value == null ? "" : value);
        }
    }

    private void resetEditableOptionField(VBox pane, String value, String imagePath) {
        VBox viewBox = null;
        VBox editBox = null;

        for (Node node : pane.getChildren()) {
            if ("view".equals(node.getUserData())) {
                viewBox = (VBox) node;
            } else if ("edit".equals(node.getUserData())) {
                editBox = (VBox) node;
            }
        }

        if (viewBox != null) {
            Label optionLabel = (Label) viewBox.getChildren().get(0);
            String optionTitle = optionLabel.getText().replace("Option ", "");

            viewBox.getChildren().clear();

            Label lblKey = new Label("Option " + optionTitle);
            lblKey.getStyleClass().add("option-label");

            Label lblText = new Label(value == null ? "" : value);
            lblText.getStyleClass().add("option-text");
            lblText.setWrapText(true);

            viewBox.getChildren().addAll(lblKey, lblText);

            Node previewNode = createImagePreviewNode(imagePath, false);
            if (previewNode != null) {
                viewBox.getChildren().add(previewNode);
            }
        }

        if (editBox != null) {
            TextField textField = (TextField) editBox.getChildren().get(1);
            HBox pathRow = (HBox) editBox.getChildren().get(3);
            TextField imageField = (TextField) pathRow.getChildren().get(0);
            ImageView preview = (ImageView) editBox.getChildren().get(4);

            textField.setText(value == null ? "" : value);
            imageField.setText(imagePath == null ? "" : imagePath);
            loadImageToPreview(preview, imagePath);
        }
    }

    private void resetEditableImageField(VBox pane, String value) {
        VBox viewBox = null;
        VBox editBox = null;

        for (Node node : pane.getChildren()) {
            if ("view".equals(node.getUserData())) {
                viewBox = (VBox) node;
            } else if ("edit".equals(node.getUserData())) {
                editBox = (VBox) node;
            }
        }

        if (viewBox != null) {
            viewBox.getChildren().clear();
            Node previewNode = createImagePreviewNode(value, true);
            if (previewNode != null) {
                viewBox.getChildren().add(previewNode);
            }
        }

        if (editBox != null) {HBox pathRow = (HBox) editBox.getChildren().get(0);
            TextField txtPath = (TextField) pathRow.getChildren().get(0);
            VBox previewWrap = (VBox) editBox.getChildren().get(1);
            ImageView preview = (ImageView) previewWrap.getChildren().get(0);

            txtPath.setText(value == null ? "" : value);
            loadImageToPreview(preview, value);
        }
    }

    private void resetEditableCorrectField(VBox pane, String value) {
        Label badge = null;
        VBox editBox = null;

        for (Node node : pane.getChildren()) {
            if ("view".equals(node.getUserData())) {
                badge = (Label) node;
            } else if ("edit".equals(node.getUserData())) {
                editBox = (VBox) node;
            }
        }

        if (badge != null) {
            badge.setText("Correct Answer: " + (value == null ? "-" : value));
        }

        if (editBox != null) {
            @SuppressWarnings("unchecked")
            ComboBox<String> combo = (ComboBox<String>) editBox.getChildren().get(1);
            combo.setValue(value == null || value.isBlank() ? "A" : value.toUpperCase());
        }
    }

    private String getTextAreaValue(VBox pane) {
        for (Node node : pane.getChildren()) {
            if ("edit".equals(node.getUserData())) {
                TextArea textArea = (TextArea) node;
                return textArea.getText();
            }
        }
        return "";
    }

    private String getOptionImageValue(VBox pane) {
        for (Node node : pane.getChildren()) {
            if ("edit".equals(node.getUserData())) {
                VBox editBox = (VBox) node;
                HBox pathRow = (HBox) editBox.getChildren().get(3);
                TextField imageField = (TextField) pathRow.getChildren().get(0);
                return imageField.getText() == null ? "" : imageField.getText().trim();
            }
        }
        return "";
    }

    private String getOptionTextValue(VBox pane) {
        for (Node node : pane.getChildren()) {
            if ("edit".equals(node.getUserData())) {
                VBox editBox = (VBox) node;
                TextField textField = (TextField) editBox.getChildren().get(1);
                return textField.getText() == null ? "" : textField.getText().trim();
            }
        }
        return "";
    }

    private String getImageFieldValue(VBox pane) {
        for (Node node : pane.getChildren()) {
            if ("edit".equals(node.getUserData())) {
                VBox editBox = (VBox) node;
                HBox pathRow = (HBox) editBox.getChildren().get(0);
                TextField txtPath = (TextField) pathRow.getChildren().get(0);
                return txtPath.getText() == null ? "" : txtPath.getText().trim();
            }
        }
        return "";
    }

    private String getCorrectFieldValue(VBox pane) {
        for (Node node : pane.getChildren()) {
            if ("edit".equals(node.getUserData())) {
                VBox editBox = (VBox) node;
                @SuppressWarnings("unchecked")
                ComboBox<String> combo = (ComboBox<String>) editBox.getChildren().get(1);
                return combo.getValue() == null ? "" : combo.getValue();
            }
        }
        return "";
    }

    private void focusFirstField(VBox pane) {
        for (Node node : pane.getChildren()) {
            if ("edit".equals(node.getUserData())) {
                if (node instanceof TextArea) {
                    node.requestFocus();
                    return;
                }

                VBox editBox = (VBox) node;
                Node input = editBox.getChildren().get(0);

                if (input instanceof HBox) {
                    Node first = ((HBox) input).getChildren().get(0);
                    first.requestFocus();
                    if (first instanceof TextField) {
                        TextField tf = (TextField) first;
                        tf.positionCaret(tf.getText().length());
                    }
                    return;
                }

                if (input instanceof TextField) {
                    TextField tf = (TextField) input;
                    tf.requestFocus();
                    tf.positionCaret(tf.getText().length());
                    return;
                }
            }
        }
    }

    @FXML
    private void onRefresh() {
        double currentScroll = scrollPane == null ? 0.0 : scrollPane.getVvalue();
        loadQuestions();

        Platform.runLater(() -> {
            Platform.runLater(() -> {
                if (scrollPane != null) {
                    scrollPane.layout();
                    scrollPane.setVvalue(currentScroll);
                }
            });
        });
    }

    @FXML
    private void goBack(ActionEvent event) {
        switchscene.change(event, "create_question.fxml");
    }

    @FXML
    private void onSubmit(ActionEvent event) {
        try {
            if (examId <= 0) {
                lblMessage.setStyle("-fx-text-fill: red;");
                lblMessage.setText("Exam not found.");
                return;
            }

            boolean confirm = switchscene.confirmApprove(
                    (Node) event.getSource(),
                    "Are you sure you want to submit this exam?"
            );

            if (!confirm) {
                return;
            }

            boolean ok = examDAO.submitExam(examId);

            if (ok) {
                lblMessage.setStyle("-fx-text-fill: green;");
                lblMessage.setText("Exam submitted successfully.");

                switchscene ss = new switchscene();
                ss.change(event, "create_question.fxml");

            } else {
                lblMessage.setStyle("-fx-text-fill: red;");
                lblMessage.setText("Submit failed.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setStyle("-fx-text-fill: red;");
            lblMessage.setText("Error: " + e.getMessage());
        }
    }
}