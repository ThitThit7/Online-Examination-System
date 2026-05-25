package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.examDAO;
import examDAO.questionDAO;
import examModel.questionModel;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class addQuestionController {

    @FXML private TextArea txtQuestion;
    @FXML private TextField txtOptionA;
    @FXML private TextField txtOptionB;
    @FXML private TextField txtOptionC;
    @FXML private TextField txtOptionD;
    @FXML private ComboBox<String> cmbCorrect;
    @FXML private Label lblMessage;
    @FXML private Label lblExamName;

    @FXML private VBox questionImageBox;
    @FXML private ImageView imgQuestionPreview;

    @FXML private VBox optionAImageBox;
    @FXML private ImageView imgOptionAPreview;

    @FXML private VBox optionBImageBox;
    @FXML private ImageView imgOptionBPreview;

    @FXML private VBox optionCImageBox;
    @FXML private ImageView imgOptionCPreview;

    @FXML private VBox optionDImageBox;
    @FXML private ImageView imgOptionDPreview;

    private int currentExamId;
    private String currentExamName;

    private String questionImagePath;
    private String optionAImagePath;
    private String optionBImagePath;
    private String optionCImagePath;
    private String optionDImagePath;

    @FXML
    public void initialize() {
        cmbCorrect.setItems(FXCollections.observableArrayList("A", "B", "C", "D"));
        cmbCorrect.setPromptText("Choose...");
        cmbCorrect.setValue(null);

        cmbCorrect.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null || item.isBlank()) {
                    setText("Choose...");
                } else {
                    setText(item);
                }
            }
        });

        cmbCorrect.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
            }
        });

        lblMessage.setText("");

        hideImagePreview(questionImageBox, imgQuestionPreview);
        hideImagePreview(optionAImageBox, imgOptionAPreview);
        hideImagePreview(optionBImageBox, imgOptionBPreview);
        hideImagePreview(optionCImageBox, imgOptionCPreview);
        hideImagePreview(optionDImageBox, imgOptionDPreview);
    }

    public void setExamInfo(int examId, String examName) {
        this.currentExamId = examId;
        this.currentExamName = examName;
        lblExamName.setText("Add Questions for " + examName);
    }


    @FXML
    private void chooseQuestionImage() {
        String path = chooseAndCopyImage();
        if (path != null) {
            questionImagePath = path;
            showImagePreview(questionImageBox, imgQuestionPreview, path);
        }
    }

    @FXML
    private void chooseOptionAImage() {
        String path = chooseAndCopyImage();
        if (path != null) {
            optionAImagePath = path;
            showImagePreview(optionAImageBox, imgOptionAPreview, path);
        }
    }

    @FXML
    private void chooseOptionBImage() {
        String path = chooseAndCopyImage();
        if (path != null) {
            optionBImagePath = path;
            showImagePreview(optionBImageBox, imgOptionBPreview, path);
        }
    }

    @FXML
    private void chooseOptionCImage() {
        String path = chooseAndCopyImage();
        if (path != null) {
            optionCImagePath = path;
            showImagePreview(optionCImageBox, imgOptionCPreview, path);
        }
    }

    @FXML
    private void chooseOptionDImage() {String path = chooseAndCopyImage();
        if (path != null) {
            optionDImagePath = path;
            showImagePreview(optionDImageBox, imgOptionDPreview, path);
        }
    }


    @FXML
    private void removeQuestionImage() {
        questionImagePath = null;
        hideImagePreview(questionImageBox, imgQuestionPreview);
    }

    @FXML
    private void removeOptionAImage() {
        optionAImagePath = null;
        hideImagePreview(optionAImageBox, imgOptionAPreview);
    }

    @FXML
    private void removeOptionBImage() {
        optionBImagePath = null;
        hideImagePreview(optionBImageBox, imgOptionBPreview);
    }

    @FXML
    private void removeOptionCImage() {
        optionCImagePath = null;
        hideImagePreview(optionCImageBox, imgOptionCPreview);
    }

    @FXML
    private void removeOptionDImage() {
        optionDImagePath = null;
        hideImagePreview(optionDImageBox, imgOptionDPreview);
    }

    @FXML
    private void handleSave() {
        try {
            String question = txtQuestion.getText() == null ? "" : txtQuestion.getText().trim();
            String optionA = txtOptionA.getText() == null ? "" : txtOptionA.getText().trim();
            String optionB = txtOptionB.getText() == null ? "" : txtOptionB.getText().trim();
            String optionC = txtOptionC.getText() == null ? "" : txtOptionC.getText().trim();
            String optionD = txtOptionD.getText() == null ? "" : txtOptionD.getText().trim();
            String correct = cmbCorrect.getValue();

            //check whether exam exists or not
            if (currentExamId <= 0) {
                showTemporaryMessage("Exam not found.", false);
                return;
            }

            if (question.isEmpty()) {
                showTemporaryMessage("Question is required.", false);
                return;
            }

            boolean optionAEmpty = optionA.isEmpty() && isBlank(optionAImagePath);
            boolean optionBEmpty = optionB.isEmpty() && isBlank(optionBImagePath);
            boolean optionCEmpty = optionC.isEmpty() && isBlank(optionCImagePath);
            boolean optionDEmpty = optionD.isEmpty() && isBlank(optionDImagePath);

            if (optionAEmpty || optionBEmpty || optionCEmpty || optionDEmpty) {
                showTemporaryMessage("Each option needs text or image.", false);
                return;
            }

            if (correct == null || correct.isBlank()) {
                showTemporaryMessage("Please choose correct option.", false);
                return;
            }

            questionModel q = new questionModel();
            q.setExamId(currentExamId);
            q.setQuestion(question);
            q.setOptionA(optionA);
            q.setOptionB(optionB);
            q.setOptionC(optionC);
            q.setOptionD(optionD);
            q.setCorrect(correct);

            // image paths
            q.setQuestionImage(questionImagePath);
            q.setOptionAImage(optionAImagePath);
            q.setOptionBImage(optionBImagePath);
            q.setOptionCImage(optionCImagePath);
            q.setOptionDImage(optionDImagePath);

            questionDAO dao = new questionDAO();
            boolean ok = dao.insert(q);

            if (ok) {
                try {
                    new examDAO().refreshFullMarkByQuestionCount(currentExamId); //set full mark
                } catch (Exception ignored) {
                }

                clearForm();
                showTemporaryMessage("Question added successfully!", true);
            } else {
                showTemporaryMessage("Failed to save question.", false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            showTemporaryMessage("Error saving question.", false);
        }
    }

    private String chooseAndCopyImage() {
        try {
            FileChooser chooser = new FileChooser(); //to choose file
            chooser.setTitle("Choose Image");
            chooser.getExtensionFilters().addAll( //can choose only image file
                    new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp")
            );

            Stage stage = (Stage) txtQuestion.getScene().getWindow();
            File selectedFile = chooser.showOpenDialog(stage);

            if (selectedFile == null) {
                return null;
            }

            //get file path
            Path uploadDir = Paths.get("uploads", "questions");
            Files.createDirectories(uploadDir); //create path if no file path

            // file name with time stamp not to overload
            String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
            Path targetPath = uploadDir.resolve(fileName);

            //copy chose file to uploads folder
            Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            return targetPath.toString().replace("\\", "/");

        } catch (Exception e) {
            e.printStackTrace();
            showTemporaryMessage("Image upload failed.", false);
            return null;
        }
    }

    private void showImagePreview(VBox box, ImageView imageView, String path) {
        try {
            File file = new File(path);
            Image image = new Image(file.toURI().toString());

            imageView.setImage(image);

            box.setVisible(true);
            box.setManaged(true);

        } catch (Exception e) {
            e.printStackTrace();
            showTemporaryMessage("Cannot preview image.", false);
        }
    }

    //no image
    private void hideImagePreview(VBox box, ImageView imageView) {
        imageView.setImage(null);
        box.setVisible(false);
        box.setManaged(false);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void clearForm() {
        txtQuestion.clear();
        txtOptionA.clear();
        txtOptionB.clear();
        txtOptionC.clear();
        txtOptionD.clear();

        cmbCorrect.getSelectionModel().clearSelection();
        cmbCorrect.setValue(null);

        questionImagePath = null;
        optionAImagePath = null;
        optionBImagePath = null;
        optionCImagePath = null;
        optionDImagePath = null;

        hideImagePreview(questionImageBox, imgQuestionPreview);
        hideImagePreview(optionAImageBox, imgOptionAPreview);
        hideImagePreview(optionBImageBox, imgOptionBPreview);
        hideImagePreview(optionCImageBox, imgOptionCPreview);
        hideImagePreview(optionDImageBox, imgOptionDPreview);
    }

    private void showTemporaryMessage(String message, boolean success) {
        lblMessage.setText(message);

        if (success) {
            lblMessage.getStyleClass().remove("msg");
            if (!lblMessage.getStyleClass().contains("msg-success")) {
                lblMessage.getStyleClass().add("msg-success");
            }
        } else {
            lblMessage.getStyleClass().remove("msg-success");
            if (!lblMessage.getStyleClass().contains("msg")) {
                lblMessage.getStyleClass().add("msg");
            }
        }

        //set text by 3 seconds
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(e -> lblMessage.setText(""));
        pause.play();
    }

    @FXML
    private void goBack(ActionEvent event) {
        switchscene.change(event,"create_question.fxml");
    }
}