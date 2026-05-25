package com.example.examproject;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;

public class switchscene {

    public static void change(ActionEvent event, String fxmlFile) {
        try {
            Parent root = loadFXML(fxmlFile);

            // Get the current stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // GET THE CURRENT SCENE instead of creating a new one
            Scene scene = stage.getScene();

            if (scene == null) {
                // Fallback if no scene exists yet
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
                stage.setScene(scene);
            } else {
                // SWAP THE ROOT ONLY - This prevents the flash
                scene.setRoot(root);
            }

            // Maintain fullscreen
            stage.setFullScreenExitHint("");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
            stage.setFullScreen(true);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void changeMouse(MouseEvent event, String fxmlFile) {
        try {
            Parent root = loadFXML(fxmlFile);

            // Get the current stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            // GET THE CURRENT SCENE instead of creating a new one
            Scene scene = stage.getScene();

            if (scene == null) {
                // Fallback if no scene exists yet
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
                stage.setScene(scene);
            } else {
                // SWAP THE ROOT ONLY - This prevents the flash
                scene.setRoot(root);
            }

            // Maintain fullscreen
            stage.setFullScreen(true);
            stage.setFullScreenExitHint("");
            stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void handleOpenPopup(ActionEvent event, String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(switchscene.class.getResource("/com/example/examproject/" + fxmlFile));
            Parent root = loader.load();

            Stage popupStage = new Stage();
            popupStage.setTitle("Online Exam System");
            popupStage.setScene(new Scene(root));
            popupStage.initModality(Modality.APPLICATION_MODAL);

            Stage mainStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            popupStage.initOwner(mainStage);

            popupStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // YES button style
    static String yesNormal = """
            -fx-background-color: linear-gradient(to right, #f97316, #ef4444);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-background-radius: 6;
            -fx-padding: 6 14;
            """;

   static String yesHover = """
            -fx-background-color: linear-gradient(to right, #ea580c, #dc2626);
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-background-radius: 6;
            -fx-padding: 6 14;
        """;

    // NO button style
    static String noNormal = """
            -fx-background-color: #e5e7eb;
            -fx-text-fill: #111827;
            -fx-background-radius: 6;
            -fx-padding: 6 14;
        """;

    static String noHover = """
            -fx-background-color: #d1d5db;
            -fx-text-fill: #111827;
            -fx-background-radius: 6;
            -fx-padding: 6 14;
        """;

    public static boolean confirmDelete(Node ownerNode, String message) {
        Stage owner = (Stage) ownerNode.getScene().getWindow();
        final boolean[] confirmed = {false};

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setResizable(false);

        Label lblHeader = new Label("Delete Confirmation");
        lblHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Label lblContent = new Label(message);
        lblContent.setWrapText(true);
        lblContent.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280;");

        Button btnYes = new Button("🗑 Yes");
        Button btnNo = new Button("✅ Cancel");

        btnYes.setStyle(yesNormal);
        btnNo.setStyle(noNormal);

        // hover effect
        btnYes.setOnMouseEntered(e -> btnYes.setStyle(yesHover));
        btnYes.setOnMouseExited(e -> btnYes.setStyle(yesNormal));

        btnNo.setOnMouseEntered(e -> btnNo.setStyle(noHover));
        btnNo.setOnMouseExited(e -> btnNo.setStyle(noNormal));

        btnYes.setOnAction(e -> {
            confirmed[0] = true;
            dialog.close();
        });

        btnNo.setOnAction(e -> dialog.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonBox = new HBox(10, btnYes,spacer, btnNo);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(15, lblHeader, lblContent, buttonBox);
        root.setPadding(new Insets(20));
        root.setStyle("""
        -fx-background-color: white;
        -fx-background-radius: 10;
        -fx-border-radius: 10;
        -fx-border-color: #e5e7eb;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0.2, 0, 4);
        """);

        Scene scene = new Scene(root, 420, 160);
        dialog.setScene(scene);
        dialog.showAndWait();

        owner.toFront();
        owner.requestFocus();

        return confirmed[0];
    }

    public static boolean confirmApprove(Node ownerNode, String message) {
        Stage owner = (Stage) ownerNode.getScene().getWindow();
        final boolean[] confirmed = {false};

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setResizable(false);

        Label lblHeader = new Label("Approve Confirmation");
        lblHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Label lblContent = new Label(message);
        lblContent.setWrapText(true);
        lblContent.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280;");

        Button btnYes = new Button("✅ Yes");
        Button btnNo = new Button("✅ Cancel");

        btnYes.setStyle(yesNormal);
        btnNo.setStyle(noNormal);

        // hover effect
        btnYes.setOnMouseEntered(e -> btnYes.setStyle(yesHover));
        btnYes.setOnMouseExited(e -> btnYes.setStyle(yesNormal));

        btnNo.setOnMouseEntered(e -> btnNo.setStyle(noHover));
        btnNo.setOnMouseExited(e -> btnNo.setStyle(noNormal));
        btnYes.setOnAction(e -> {
            confirmed[0] = true;
            dialog.close();
        });

        btnNo.setOnAction(e -> dialog.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonBox = new HBox(10, btnYes, spacer, btnNo);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(15, lblHeader, lblContent, buttonBox);
        root.setPadding(new Insets(20));
        root.setStyle("""
        -fx-background-color: white;
        -fx-background-radius: 10;
        -fx-border-radius: 10;
        -fx-border-color: #e5e7eb;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0.2, 0, 4);
        """);

        Scene scene = new Scene(root, 420, 160);
        dialog.setScene(scene);
        dialog.showAndWait();

        owner.toFront();
        owner.requestFocus();

        return confirmed[0];
    }

    public static boolean confirmRestore(Node ownerNode, String message) {
        Stage owner = (Stage) ownerNode.getScene().getWindow();
        final boolean[] confirmed = {false};

        Stage dialog = new Stage();
        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setResizable(false);

        Label lblHeader = new Label("Restore Confirmation");
        lblHeader.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #111827;");

        Label lblContent = new Label(message);
        lblContent.setWrapText(true);
        lblContent.setStyle("-fx-font-size: 13px; -fx-text-fill: #6b7280;");

        Button btnYes = new Button("✅ Yes");
        Button btnNo = new Button("✅ Cancel");

        btnYes.setStyle(yesNormal);
        btnNo.setStyle(noNormal);

        // hover effect
        btnYes.setOnMouseEntered(e -> btnYes.setStyle(yesHover));
        btnYes.setOnMouseExited(e -> btnYes.setStyle(yesNormal));

        btnNo.setOnMouseEntered(e -> btnNo.setStyle(noHover));
        btnNo.setOnMouseExited(e -> btnNo.setStyle(noNormal));
        btnYes.setOnAction(e -> {
            confirmed[0] = true;
            dialog.close();
        });

        btnNo.setOnAction(e -> dialog.close());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttonBox = new HBox(10, btnYes, spacer, btnNo);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        VBox root = new VBox(15, lblHeader, lblContent, buttonBox);
        root.setPadding(new Insets(20));
        root.setStyle("""
        -fx-background-color: white;
        -fx-background-radius: 10;
        -fx-border-radius: 10;
        -fx-border-color: #e5e7eb;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0.2, 0, 4);
        """);

        Scene scene = new Scene(root, 420, 160);
        dialog.setScene(scene);
        dialog.showAndWait();

        owner.toFront();
        owner.requestFocus();

        return confirmed[0];
    }


    private static Parent loadFXML(String fxmlFile) throws IOException {
        // Try different path variations
        String[] possiblePaths = {
                "/com/example/examproject/" + fxmlFile,
                fxmlFile,
                "/" + fxmlFile
        };

        FXMLLoader loader = null;
        for (String path : possiblePaths) {
            URL url = switchscene.class.getResource(path);
            if (url != null) {
                loader = new FXMLLoader(url);
                break;
            }
        }

        if (loader == null) {
            throw new IOException("FXML file not found: " + fxmlFile);
        }

        return loader.load();
    }

}