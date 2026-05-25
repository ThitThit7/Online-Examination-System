package com.example.examproject.student;

import com.example.examproject.PasswordUtil;
import com.example.examproject.common.BaseRegistrationController;
import examDAO.courseDAO;
import examDAO.studentRegDAO;
import examDAO.subjectDAO;
import examModel.courseModel;
import examModel.studentRegModel;
import examModel.subjectModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class studentRegistrationController extends BaseRegistrationController {

    @FXML
    private TextField txtName;

    @FXML
    private ComboBox<courseModel> combo;

    @FXML
    private ComboBox<String> comboYear;

    @FXML
    private DatePicker dob;

    @FXML
    private FlowPane subjectPane;

    private final subjectDAO subjectDao = new subjectDAO();
    private final courseDAO courseDAO = new courseDAO();
    private final List<CheckBox> subjectCheckBoxes = new ArrayList<>();
    private final studentRegDAO studentRegDAO = new studentRegDAO();

    @Override
    protected void initializeData() {
        comboYear.getItems().addAll("1st year", "2nd year", "3rd year", "4th year", "5th year");
        combo.setItems(FXCollections.observableArrayList(courseDAO.getAllCourses()));

        dob.setEditable(false);
        dob.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.isAfter(LocalDate.now())) {
                    setDisable(true);
                }
            }
        });

        combo.valueProperty().addListener((obs, oldVal, newVal) -> loadSubjectsForCourse(newVal));
    }

    private void loadSubjectsForCourse(courseModel course) {
        subjectPane.getChildren().clear();
        subjectCheckBoxes.clear();

        if (course == null) {
            return;
        }

        List<subjectModel> subjects = subjectDao.getSubjectsByCourseId(course.getId());

        for (subjectModel subject : subjects) {
            CheckBox cb = new CheckBox(subject.getName());
            cb.setUserData(subject.getId());
            subjectCheckBoxes.add(cb);
            subjectPane.getChildren().add(cb);
        }
    }

    private List<Integer> getSelectedSubjectIds() {
        List<Integer> ids = new ArrayList<>();

        for (CheckBox cb : subjectCheckBoxes) {
            if (cb.isSelected()) {
                ids.add((Integer) cb.getUserData());
            }
        }

        return ids;
    }

    @FXML
    public void register() throws Exception {
        clearMessage();

        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
        String password = getCurrentPassword() == null ? "" : getCurrentPassword().trim();
        LocalDate birthDate = dob.getValue();

        courseModel dept = combo.getValue();
        String year = comboYear.getValue();
        List<Integer> selectedSubjects = getSelectedSubjectIds();

        if (name.isBlank() || email.isBlank() || password.isBlank() || dept == null
                || selectedSubjects.isEmpty() || birthDate == null || year == null) {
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

        studentRegModel s = new studentRegModel();
        s.setName(name);
        s.setEmail(email);
        s.setPassword(hashedPassword);
        s.setCourseId(dept.getId());
        s.setDate_of_birth(Date.valueOf(birthDate));
        s.setYear(year);
        s.setStatus("PENDING");

        if (studentRegDAO.insertWithSubjects(s, selectedSubjects)) {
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
        combo.setValue(null);

        comboYear.getSelectionModel().clearSelection();
        dob.setValue(null);

        subjectPane.getChildren().clear();
        subjectCheckBoxes.clear();
    }
}