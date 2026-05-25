package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.studentDAO;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;

import java.util.Map;

public class studentsAppearedChartController {

    @FXML
    private Label lblAvatar;
    @FXML private Label lblUser;
    @FXML private Label lblStatus;
    @FXML private BarChart<String, Number> barChart;
    @FXML private NumberAxis yAxis;

    private final studentDAO studentDao = new studentDAO();

    @FXML
    public void initialize() {

        String teacherName = TeacherSession.getTeacherName();
        lblUser.setText("Welcome " + teacherName);
        lblAvatar.setText(teacherNavController.getAvatarLetter(teacherName));

        barChart.setCategoryGap(60);
        barChart.setBarGap(20);
        loadStudentYearChart();
    }

    private void loadStudentYearChart() {
        try {
            int teacherId = TeacherSession.getTeacherId();
            Map<String, Integer> yearCounts = studentDao.getStudentCountByYearForTeacher(teacherId);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.getData().add(new XYChart.Data<>("1st Year", yearCounts.getOrDefault("1st year", 0)));
            series.getData().add(new XYChart.Data<>("2nd Year", yearCounts.getOrDefault("2nd year", 0)));
            series.getData().add(new XYChart.Data<>("3rd Year", yearCounts.getOrDefault("3rd year", 0)));
            series.getData().add(new XYChart.Data<>("4th Year", yearCounts.getOrDefault("4th year", 0)));
            series.getData().add(new XYChart.Data<>("5th Year", yearCounts.getOrDefault("5th year", 0)));

            int maxCount = 0;
            for (Integer count : yearCounts.values()) {
                if (count != null && count > maxCount) {
                    maxCount = count;
                }
            }

            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(Math.max(5, maxCount + 1)); //show at least 5 or max+1
            yAxis.setTickUnit(1); //add each tick 1 by 1

            barChart.getData().clear();
            barChart.getData().add(series);

            Platform.runLater(() -> {
                for (XYChart.Series<String, Number> s : barChart.getData()) {
                    for (XYChart.Data<String, Number> d : s.getData()) {

                        Node bar = d.getNode();
                        int value = d.getYValue().intValue();

                        //color match by student count
                        String color;
                        if (value <= 5) {
                            color = "#ef5350"; //red
                        } else if (value <= 10) {
                            color = "#ffb300"; //yellow
                        } else {
                            color = "#42a5f5"; //blue
                        }

                        bar.setStyle(
                                "-fx-background-color: " + color + ";" +
                                        "-fx-background-radius: 4;"
                        );

                        //text(count) on bar
                        Text dataText = new Text(String.valueOf(value));
                        dataText.setStyle("-fx-font-weight: bold; -fx-fill: #1f2937;");
                        if (bar instanceof StackPane stackPane) {
                            stackPane.getChildren().removeIf(node -> node instanceof Text);
                            stackPane.getChildren().add(dataText);
                        }
                    }
                }
            });

            lblStatus.setText("");

        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Failed to load chart.");
        }
    }

    public void onDashboard(ActionEvent event) {
        switchscene.change(event,"teacher_dashboard.fxml");
    }

    public void onLogout(ActionEvent event) {
        switchscene.change(event,"home.fxml");
    }

    public void goBack(ActionEvent event) {
        switchscene.change(event,"students_appeared.fxml");
    }
}