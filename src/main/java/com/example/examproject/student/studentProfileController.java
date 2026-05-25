package com.example.examproject.student;

import com.example.examproject.common.BaseProfileController;
import examDAO.studentDAO;
import examDAO.studentRegDAO;
import examModel.studentModel;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.sql.Date;
import java.time.LocalDate;

public class studentProfileController extends BaseProfileController {

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtDepartment;

    @FXML
    private TextField txtSubject;

    @FXML
    private ComboBox<String> cbYear;

    @FXML
    private DatePicker dpDob;

    @FXML
    private Label lblMsg;

    @FXML
    private Label lblAvatar;

    @FXML
    private Label lblStudentName;

    @FXML
    private Label lblStudentEmail;

    @FXML
    private Label lblStudentDept;

    @FXML
    private Label lblStudentSubject;

    @FXML
    private Label lblStudentYear;

    @FXML
    private Label lblDob;

    @FXML
    private Label lblRegisterDate;

    private final studentDAO dao = new studentDAO();
    private final studentRegDAO regDao = new studentRegDAO();

    private studentModel student;

    @FXML
    public void initialize() {
        txtName.textProperty().addListener((obs, oldVal, newVal) ->
                lblAvatar.setText(studentNavController.getAvatar(newVal))
        );

        cbYear.getItems().addAll(
                "1st year",
                "2nd year",
                "3rd year",
                "4th year",
                "5th year"
        );

        dpDob.setEditable(false);
        dpDob.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                if (date != null && date.isAfter(LocalDate.now())) {
                    setDisable(true);
                }
            }
        });

        loadStudent();
    }

    private void loadStudent() {
        try {
            int studentId = StudentSession.getStudentId();
            student = dao.getStudentById(studentId);

            if (student == null) {
                showMessage(lblMsg, "Student profile not found.", "red");
                return;
            }

            txtName.setText(student.getName());
            txtEmail.setText(student.getEmail());
            txtDepartment.setText(student.getDepartment() == null ? "" : student.getDepartment());
            txtSubject.setText(student.getSubject() == null ? "" : student.getSubject());
            cbYear.setValue(student.getYear());

            if (student.getDate_of_birth() != null) {
                dpDob.setValue(student.getDate_of_birth().toLocalDate());
            } else {
                dpDob.setValue(null);
            }

            refreshSummary();

        } catch (Exception e) {
            e.printStackTrace();
            showMessage(lblMsg, "Error loading profile.", "red");
        }
    }

    private void refreshSummary() {
        String name = txtName.getText() == null ? "" : txtName.getText().trim();

        lblStudentName.setText(name);
        lblStudentEmail.setText(txtEmail.getText() == null ? "" : txtEmail.getText());
        lblStudentDept.setText("Department: " + (txtDepartment.getText() == null ? "" : txtDepartment.getText()));
        lblStudentSubject.setText("Subject: " + (txtSubject.getText() == null ? "" : txtSubject.getText()));
        lblStudentYear.setText("Year: " + (cbYear.getValue() == null ? "" : cbYear.getValue()));

        // Check for null and format date to dd-MM-yyyy
        String dob = (student.getDate_of_birth() == null) ? "-" : new java.text.SimpleDateFormat("dd-MM-yyyy").format(student.getDate_of_birth());
        lblDob.setText("Date of Birth: "+dob);

        // Check for null and format date to dd-MM-yyyy
        String registerDate = (student.getRegisterDate() == null) ? "-" : new java.text.SimpleDateFormat("dd-MM-yyyy").format(student.getRegisterDate());
        lblRegisterDate.setText("Registered Date: "+registerDate);

        if (!name.isEmpty()) {
            lblAvatar.setText(studentNavController.getAvatar(name));
        } else {
            lblAvatar.setText("S");
        }
    }

    @FXML
    private void onOpenChangePassword() {
        openChangePasswordDialog(
                txtName.getScene().getWindow(),
                lblMsg,
                student.getPassword(),
                hashedPassword -> {
                    try {return dao.updatePassword(student.getStudentId(), hashedPassword);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                },
                hashedPassword -> {
                    student.setPassword(hashedPassword);
                    System.out.println("student password model updated");
                }
        );
    }

    @FXML
    private void onReset() {
        loadStudent();
        lblMsg.setText("");
    }

    @FXML
    private void onUpdateProfile() {
        try {
            String name = txtName.getText() == null ? "" : txtName.getText().trim();
            String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();
            String year = cbYear.getValue();

            if (name.isEmpty() || email.isEmpty() || year == null || dpDob.getValue() == null) {
                showMessage(lblMsg, "Please fill all fields.", "red");
                return;
            }

            if (!isValidEmail(email)) {
                showMessage(lblMsg, "Email must end with @gmail.com", "red");
                return;
            }

            student.setName(name);
            student.setEmail(email);
            student.setYear(year);
            student.setDate_of_birth(Date.valueOf(dpDob.getValue()));

            boolean ok = regDao.requestProfileUpdate(student);

            if (ok) {
                showMessage(lblMsg, "Update request sent. Waiting for admin approval.", "green");
                refreshSummary();
            } else {
                showMessage(lblMsg, "Failed to send update request.", "red");
            }

        } catch (Exception e) {
            e.printStackTrace();
            showMessage(lblMsg, "Error updating profile.", "red");
        }
    }
}