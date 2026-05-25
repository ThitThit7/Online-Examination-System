package com.example.examproject.teacher;

import com.example.examproject.PasswordUtil;
import com.example.examproject.common.BaseRegistrationController;
import examDAO.courseDAO;
import examDAO.subjectDAO;
import examDAO.teacherRegDAO;
import examModel.courseModel;
import examModel.subjectModel;
import examModel.teacherRegModel;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

public class teacherRegistrationController extends BaseRegistrationController {

    @FXML
    private ComboBox<courseModel> combo;

    @FXML
    private ComboBox<subjectModel> combo1;

    @FXML
    private TextField txtName;

    private final courseDAO courseDAO = new courseDAO();
    private final subjectDAO subjectDAO = new subjectDAO();
    private final teacherRegDAO teacherRegDAO = new teacherRegDAO();

    @Override
    protected void initializeData() {
        combo.setItems(FXCollections.observableArrayList(courseDAO.getAllCourses()));
        combo.setOnAction(this::selectDepartment);
        combo1.setDisable(true);
    }

    private void selectDepartment(ActionEvent event) {
        courseModel dept = combo.getValue();

        combo1.getItems().clear();
        combo1.setValue(null);

        if (dept == null) {
            combo1.setDisable(true);
            return;
        }

        combo1.setDisable(false);
        combo1.setItems(FXCollections.observableArrayList(subjectDAO.getSubjectsByCourseId(dept.getId())));
    }

    @FXML
    public void register() {
        clearMessage();

        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String password = getCurrentPassword() == null ? "" : getCurrentPassword().trim();

        courseModel dept = combo.getValue();
        subjectModel subject = combo1.getValue();

        if (name.isBlank() || email.isBlank() || password.isBlank() || dept == null || subject == null) {
            showError("Please fill all required fields.");
            return;
        }

        if (!isValidEmail(email)) {
            showError("Email must end with @gmail.com");
            return;
        }

        if (!isValidPassword(password)) {
            showError("Password must be at least 6 characters and include letters and numbers.");
            return;
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        teacherRegModel t = new teacherRegModel();
        t.setName(name);
        t.setEmail(email);
        t.setPassword(hashedPassword);
        t.setCourseId(dept.getId());
        t.setSubjectId(subject.getId());
        t.setStatus("PENDING");


        if (teacherRegDAO.insertTeacher(t)) {
            showSuccess("Register success! Please wait for admin approval.");
            clearForm();
        } else {
            showError("Register failed!");
        }
    }

    private void clearForm() {
        txtName.clear();
        txtEmail.clear();
        clearPasswordFields();

        combo.getSelectionModel().clearSelection();
        combo1.getItems().clear();
        combo1.getSelectionModel().clearSelection();
        combo1.setDisable(true);
    }
}