package com.example.examproject;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ResourceBundle;

public class homeController implements Initializable {

    @FXML
    private ScrollPane scroll;

    @FXML private VBox featureSection;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        if (scroll != null) {
            scroll.setVvalue(0);
        }
    }

    //scroll feature section
    @FXML
    private void scrollToFeature() {
        Platform.runLater(() -> {

            double contentHeight = scroll.getContent().getBoundsInLocal().getHeight(); //scroll pane full height
            double viewportHeight = scroll.getViewportBounds().getHeight();
            double y = featureSection.getBoundsInParent().getMinY();

            double d = contentHeight - viewportHeight;
            if (d <= 0) {
                return;
            }

            double v = y / d;
            v = Math.max(0, Math.min(v, 1));

            scroll.setVvalue(v);
        });
    }

    @FXML
    void goAdmin(ActionEvent event) {
        switchscene.handleOpenPopup(event,"admin_login.fxml");
    }

    @FXML
    void goStudent(ActionEvent event) {
        switchscene.handleOpenPopup(event,"student_login.fxml");
    }

    @FXML
    void goTeacher(ActionEvent event) {
        switchscene.handleOpenPopup(event,"teacher_login.fxml");
    }


    }

