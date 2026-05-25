package com.example.examproject.teacher;

import com.example.examproject.common.BaseProfileController;
import examDAO.teacherDAO;
import examDAO.teacherRegDAO;
import examModel.teacherModel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class teacherProfileController extends BaseProfileController {

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtDepartment;

    @FXML
    private TextField txtSubject;

    @FXML
    private Label lblMsg;

    @FXML
    private Label lblAvatar;

    @FXML
    private Label lblTeacherName;

    @FXML
    private Label lblTeacherEmail;

    @FXML
    private Label lblTeacherDept;

    @FXML
    private Label lblTeacherSubject;

    @FXML
    private Label lblRegisterDate;

    private final teacherDAO dao = new teacherDAO();
    private final teacherRegDAO regDao = new teacherRegDAO();

    private teacherModel teacher;

    @FXML
    public void initialize() {
        txtName.textProperty().addListener((obs, oldVal, newVal) ->
                lblAvatar.setText(teacherNavController.getAvatarLetter(newVal))
        );

        loadTeacher();
    }

    private void loadTeacher() {
        try {
            teacher = dao.getTeacherById(TeacherSession.getTeacherId());

            if (teacher == null) {
                showMessage(lblMsg, "Teacher profile not found.", "red");
                return;
            }

            txtName.setText(teacher.getName());
            txtEmail.setText(teacher.getEmail());
            txtDepartment.setText(teacher.getDepartment() == null ? "" : teacher.getDepartment());
            txtSubject.setText(teacher.getSubject() == null ? "" : teacher.getSubject());

            refreshSummary();

        } catch (Exception e) {
            e.printStackTrace();
            showMessage(lblMsg, "Error loading profile.", "red");
        }
    }

    private void refreshSummary() {
        String name = txtName.getText() == null ? "" : txtName.getText().trim();

        lblTeacherName.setText(name);
        lblTeacherEmail.setText(txtEmail.getText() == null ? "" : txtEmail.getText());
        lblTeacherDept.setText("Department: " + (txtDepartment.getText() == null ? "" : txtDepartment.getText()));
        lblTeacherSubject.setText("Subject: " + (txtSubject.getText() == null ? "" : txtSubject.getText()));

        String registerDate = (teacher.getRegisterDate() == null) ? "-" : new java.text.SimpleDateFormat("dd-MM-yyyy").format(teacher.getRegisterDate());
        lblRegisterDate.setText("Registered Date: "+registerDate);

        if (!name.isEmpty()) {
            lblAvatar.setText(teacherNavController.getAvatarLetter(name));
        } else {
            lblAvatar.setText("T");
        }
    }

    @FXML
    private void onReset() {
        loadTeacher();
        lblMsg.setText("");
    }

    @FXML
    private void onUpdateProfile() {
        try {
            String name = txtName.getText() == null ? "" : txtName.getText().trim();
            String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                showMessage(lblMsg, "Please fill all fields.", "red");
                return;
            }

            if (!isValidEmail(email)) {
                showMessage(lblMsg, "Email must end with @gmail.com", "red");
                return;
            }

            teacher.setName(name);
            teacher.setEmail(email);

            boolean ok = regDao.requestProfileUpdate(teacher);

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

    @FXML
    private void onOpenChangePassword() {
        openChangePasswordDialog(
                txtName.getScene().getWindow(),
                lblMsg,
                teacher.getPassword(),
                hashedPassword -> {
                    try {
                        return dao.updatePassword(teacher.getTeacherId(), hashedPassword);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                },
                hashedPassword -> {
                    teacher.setPassword(hashedPassword);
                }
        );
    }
}