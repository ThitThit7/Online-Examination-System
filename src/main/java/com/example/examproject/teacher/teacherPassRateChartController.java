package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.resultDAO;
import examModel.teacherPassRateRowModel;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.List;

public class teacherPassRateChartController {

    @FXML
    private Label lblAvatar;
    @FXML private Label lblUser;
    @FXML private Label lblMessage;
    @FXML private AreaChart<String, Number> lineChart;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    private final resultDAO resultDao = new resultDAO();

    @FXML
    public void initialize() {
        String teacherName = TeacherSession.getTeacherName();
        lblUser.setText("Welcome " + teacherName);
        lblAvatar.setText(teacherNavController.getAvatarLetter(teacherName));

        xAxis.setLabel("Exam");
        yAxis.setLabel("Pass Rate (%)");
        yAxis.setUpperBound(110);

        loadChart();
    }

    private void loadChart() {
        try {
            int teacherId = TeacherSession.getTeacherId();
            List<teacherPassRateRowModel> list = resultDao.getPassRateChartByExamForTeacher(teacherId);

            lineChart.getData().clear();

            if (list == null || list.isEmpty()) {
                lblMessage.setText("No exam result data found.");
                return;
            }

            XYChart.Series<String, Number> series = new XYChart.Series<>();

            for (teacherPassRateRowModel row : list) {
                double rate = row.getTotalStudents() == 0 ? 0 : row.getPassRate();

                //x axis=exam title, y axis=pass rate
                XYChart.Data<String, Number> data = new XYChart.Data<>(row.getExamTitle(), rate);

                series.getData().add(data);

                data.nodeProperty().addListener((obs, oldNode, node) -> {
                    if (node != null) {
                        //label on chart(eg.85%)
                        Label valueLabel = new Label(String.format("%.0f%%", rate));
                        valueLabel.getStyleClass().add("chart-value-label");

                        StackPane.setAlignment(valueLabel, Pos.TOP_CENTER);
                        ((StackPane) node).getChildren().add(valueLabel);

                        Tooltip tooltip = new Tooltip(
                                "Exam: " + row.getExamTitle()
                                        +"\nSubject: "+row.getSubject()
                                        + "\nPass Rate: " + String.format("%.1f%%", rate)
                                        + "\nStudents: " + row.getTotalStudents()
                                        + "\nYear: "+formatYear(row.getYear())
                        );
                        Tooltip.install(node, tooltip); //show details when mouse hover

                        //dot fade animation
                        FadeTransition pointFade = new FadeTransition(Duration.millis(700), node);
                        pointFade.setFromValue(0);
                        pointFade.setToValue(1);
                        pointFade.play();
                    }
                });
            }

            lineChart.getData().add(series);
            lblMessage.setText("");

            lineChart.applyCss();
            lineChart.layout();

            //line fade animation
            if (!lineChart.getData().isEmpty() && lineChart.getData().get(0).getNode() != null) {
                FadeTransition lineFade = new FadeTransition(Duration.millis(900), lineChart.getData().get(0).getNode());
                lineFade.setFromValue(0);
                lineFade.setToValue(1);
                lineFade.play();
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblMessage.setText("Error loading chart.");
        }
    }

    private String formatYear(int year) {
        switch (year) {
            case 1:
                return "1st Year";
            case 2:
                return "2nd Year";
            case 3:
                return "3rd Year";
            default:
                return year + "th Year";
        }
    }

    @FXML
    public void onDashboard(ActionEvent e) {
        switchscene.change(e, "teacher_dashboard.fxml");
    }

    @FXML
    public void goBack(ActionEvent e) {
        switchscene.change(e, "teacher_pass_rate.fxml");
    }

    @FXML
    public void onLogout(ActionEvent e) {
        switchscene.change(e, "home.fxml");
    }
}