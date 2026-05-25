package com.example.examproject.student;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;

public class scoreController {

    @FXML
    private Label lblMark;

    @FXML
    private Label lblCorrect;

    @FXML
    private Label lblWrong;

    @FXML
    private Label lblPercentage;

    @FXML
    private PieChart resultChart;

    public void setResult(int mark, int correct, int wrong) {
        lblMark.setText(mark + " marks");
        lblCorrect.setText(String.valueOf(correct));
        lblWrong.setText(String.valueOf(wrong));

        //calculate percentage
        int total = correct + wrong;
        double percentage = 0;

        if (total > 0) {
            percentage = ((double) correct / total) * 100;
        }

        lblPercentage.setText(String.format("%.1f %%", percentage));

        //show pie chart
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        if (correct > 0) {
            pieChartData.add(new PieChart.Data("Correct", correct));
        }

        if (wrong > 0) {
            pieChartData.add(new PieChart.Data("Wrong", wrong));
        }

        resultChart.setTitle("Result Analysis");
        resultChart.setData(pieChartData);
    }
}