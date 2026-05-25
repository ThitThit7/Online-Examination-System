package com.example.examproject.admin;

import com.example.examproject.switchscene;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class adminNavController {

    @FXML
    private void onDashboard(ActionEvent e) {
        switchscene.change(e, "admin_dashboard.fxml");
    }

    @FXML
    private void onDepartments(ActionEvent e) {
        switchscene.change(e, "manage_departments.fxml");
    }

    @FXML
    private void onChart(ActionEvent e) {
        switchscene.change(e, "admin_results.fxml");
    }

    @FXML
    private void onLogout(ActionEvent e) {
        switchscene.change(e, "home.fxml");
    }
}