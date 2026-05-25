package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.examDAO;
import examDAO.subjectDAO;
import examModel.examModel;
import examModel.examTypeRowModel;
import examModel.subjectModel;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class createExamController {

    @FXML private TextField txtTitle;
    @FXML private ComboBox<String> cbDepartment;
    @FXML private ComboBox<subjectModel> cbSubject;
    @FXML private ComboBox<String> cbYear;
    @FXML private DatePicker dpDate;
    @FXML private TextField txtDuration;
    @FXML private Label lblMsg;
    @FXML private Button btnCreateExam;

    private final subjectDAO subjectDao = new subjectDAO();
    private final examDAO examDao = new examDAO();

    private int teacherId;
    private int teacherCourseId;
    private int teacherSubjectId;
    private String teacherCourseName;
    private subjectModel teacherSubject;

    private boolean editMode = false;
    private int editingExamId = -1;

    @FXML
    public void initialize() {
        teacherId = TeacherSession.getTeacherId();
        teacherCourseId = TeacherSession.getCourseId();
        teacherSubjectId = TeacherSession.getSubjectId();

        teacherCourseName = subjectDao.getCourseNameById(teacherCourseId);
        teacherSubject = subjectDao.getSubjectById(teacherSubjectId);

        setupDepartment();
        setupSubject();
        setupYear();
    }

    private void setupDepartment() {
        cbDepartment.getItems().clear();

        if (teacherCourseId > 0 && teacherCourseName != null && !teacherCourseName.trim().isEmpty()) {
            cbDepartment.setItems(FXCollections.observableArrayList(teacherCourseName));
            cbDepartment.setValue(teacherCourseName);
            cbDepartment.setDisable(false);
        } else {
            cbDepartment.setDisable(false);
            lblMsg.setStyle("-fx-text-fill:#b00020;");
            lblMsg.setText("Teacher course not found.");
        }
    }

    private void setupSubject() {
        cbSubject.getItems().clear();

        if (teacherSubject != null) {
            cbSubject.setItems(FXCollections.observableArrayList(teacherSubject));
            cbSubject.setValue(teacherSubject);
            cbSubject.setDisable(false);
        } else {
            cbSubject.setDisable(false);
            lblMsg.setStyle("-fx-text-fill:#b00020;");
            lblMsg.setText("Teacher subject not found.");
        }
    }

    private void setupYear() {
        cbYear.setItems(FXCollections.observableArrayList(
                "1st year", "2nd year", "3rd year", "4th year", "5th year"
        ));
        cbYear.setDisable(false);
    }

    public void setEditData(examTypeRowModel row) {
        try {
            editMode = true;
            editingExamId = row.getId();

            txtTitle.setText(row.getTitle());

            cbDepartment.setValue(teacherCourseName);
            cbDepartment.setDisable(true);

            if (teacherSubject != null) {
                cbSubject.setItems(FXCollections.observableArrayList(teacherSubject));
                cbSubject.setValue(teacherSubject);
            }
            cbSubject.setDisable(true);

            cbYear.setValue(formatYear(row.getYear()));

            if (row.getDate() != null) {
                dpDate.setValue(row.getDate().toLocalDate());
            }

            int duration = examDao.getExamDurationById(row.getId());
            if (duration > 0) {
                txtDuration.setText(String.valueOf(duration));
            }

            btnCreateExam.setText("Save Changes");
            lblMsg.setStyle("-fx-text-fill: green;");
            lblMsg.setText("Edit exam mode.");

        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setStyle("-fx-text-fill:#b00020;");
            lblMsg.setText("Cannot load exam data.");
        }
    }

    @FXML
    private void onCreateExam(javafx.event.ActionEvent event) {
        try {
            lblMsg.setStyle("-fx-text-fill:#b00020;");
            lblMsg.setText("");

            String title = txtTitle.getText() == null ? "" : txtTitle.getText().trim();
            String yearValue = cbYear.getValue();
            String durationText = txtDuration.getText();

            if (title.isEmpty()
                    || cbDepartment.getValue() == null
                    || cbSubject.getValue() == null
                    || yearValue == null
                    || dpDate.getValue() == null
                    || durationText == null
                    || durationText.trim().isEmpty()) {
                lblMsg.setText("Please fill all fields.");
                return;
            }

            if (teacherCourseId <= 0) {
                lblMsg.setText("Teacher course not found.");
                return;
            }

            if (teacherSubject == null || teacherSubjectId <= 0) {
                lblMsg.setText("Teacher subject not found.");
                return;
            }

            int duration;
            try {
                duration = Integer.parseInt(durationText.trim());
                if (duration <= 0) {
                    lblMsg.setText("Duration must be greater than 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                lblMsg.setText("Duration must be number (e.g. 60).");
                return;
            }

            int year = Integer.parseInt(String.valueOf(yearValue.charAt(0)));

            examModel exam = new examModel();
            exam.setTitle(title);
            exam.setTeacherId(teacherId);
            exam.setCourseId(teacherCourseId);
            exam.setSubjectId(teacherSubjectId);
            exam.setYear(year);
            exam.setDate(java.sql.Date.valueOf(dpDate.getValue()));
            exam.setDuration(duration);

            if (editMode) {
                exam.setId(editingExamId);

                boolean updated = examDao.updateExam(exam);

                if (updated) {
                    lblMsg.setStyle("-fx-text-fill: green;");
                    lblMsg.setText("Exam updated successfully!");
                } else {
                    lblMsg.setStyle("-fx-text-fill:#b00020;");
                    lblMsg.setText("Exam update failed.");
                    return;
                }

                switchscene.change(event, "create_question.fxml");

            } else {
                exam.setStatus("DRAFT");
                exam.setFullMark(0);

                int examId = examDao.insert(exam);

                if (examId <= 0) {
                    lblMsg.setStyle("-fx-text-fill:#b00020;");
                    lblMsg.setText("Exam creation failed.");
                    return;
                }

                TeacherSession.setCurrentExamId(examId);

                lblMsg.setStyle("-fx-text-fill: green;");
                lblMsg.setText("Exam created successfully!");

                clearForm();
                switchscene.change(event, "create_question.fxml");
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblMsg.setStyle("-fx-text-fill:#b00020;");
            lblMsg.setText("Error: " + e.getMessage());
        }
    }

    private void clearForm() {
        txtTitle.clear();
        dpDate.setValue(null);
        txtDuration.clear();

        cbDepartment.getItems().clear();
        if (teacherCourseName != null && !teacherCourseName.trim().isEmpty()) {
            cbDepartment.setItems(FXCollections.observableArrayList(teacherCourseName));
            cbDepartment.setValue(teacherCourseName);
        }
        cbDepartment.setDisable(true);

        cbSubject.getItems().clear();
        if (teacherSubject != null) {
            cbSubject.setItems(FXCollections.observableArrayList(teacherSubject));
            cbSubject.setValue(teacherSubject);
        }
        cbSubject.setDisable(true);

        cbYear.getSelectionModel().clearSelection();
        cbYear.setDisable(false);

        lblMsg.setText("");
    }

    private String formatYear(int year) {
        return switch (year) {
            case 1 -> "1st year";
            case 2 -> "2nd year";
            case 3 -> "3rd year";
            case 4 -> "4th year";
            case 5 -> "5th year";
            default -> year + "th year";
        };
    }
}