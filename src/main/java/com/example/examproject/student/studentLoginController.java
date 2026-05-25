package com.example.examproject.student;

import com.example.examproject.common.BaseLoginController;
import com.example.examproject.switchscene;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.sql.ResultSet;

public class studentLoginController extends BaseLoginController {

    @Override
    protected String getTableName() {
        return "student";
    }

    @Override
    protected void handleLoginSuccess(ResultSet rs, ActionEvent event) throws Exception {
        StudentSession.setStudentId(rs.getInt("id"));
        StudentSession.setStudentName(rs.getString("name"));
        StudentSession.setCourseId(rs.getInt("course_id"));
        StudentSession.setYear(rs.getString("year"));

        switchscene.change(event, "student_dashboard.fxml");
    }

    @FXML
    void goRegister(ActionEvent event) {
        switchscene.handleOpenPopup(event, "student_registration.fxml");
    }
}