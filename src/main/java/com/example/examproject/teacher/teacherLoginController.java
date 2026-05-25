package com.example.examproject.teacher;

import com.example.examproject.common.BaseLoginController;
import com.example.examproject.switchscene;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import java.sql.ResultSet;

public class teacherLoginController extends BaseLoginController {

    @Override
    protected String getTableName() {
        return "teacher";
    }

    @Override
    protected void handleLoginSuccess(ResultSet rs, ActionEvent event) throws Exception {
        TeacherSession.setTeacherId(rs.getInt("id"));
        TeacherSession.setTeacherName(rs.getString("name"));
        TeacherSession.setCourseId(rs.getInt("course_id"));
        TeacherSession.setSubjectId(rs.getInt("subject_id"));

        switchscene.change(event, "teacher_dashboard.fxml");
    }

    @FXML
    void goRegister(ActionEvent event) {
        switchscene.handleOpenPopup(event, "teacher_registration.fxml");
    }
}