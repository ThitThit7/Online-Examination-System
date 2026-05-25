package com.example.examproject.admin;

import com.example.examproject.common.BaseLoginController;
import com.example.examproject.switchscene;
import javafx.event.ActionEvent;

import java.sql.ResultSet;

public class adminLoginController extends BaseLoginController {

    @Override
    protected String getTableName() {
        return "admin";
    }

    @Override
    protected void handleLoginSuccess(ResultSet rs, ActionEvent event) throws Exception {
        switchscene.change(event, "admin_dashboard.fxml");
    }
}