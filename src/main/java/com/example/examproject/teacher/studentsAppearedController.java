package com.example.examproject.teacher;

import com.example.examproject.switchscene;
import examDAO.studentDAO;
import examModel.studentAppearRowModel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

public class studentsAppearedController {

    @FXML
    private Label lblAvatar;
    @FXML private Label lblUser;
    @FXML private Label lblSelectedYear;
    @FXML private Label lblStatus;

    @FXML private TableView<studentAppearRowModel> studentTable;
    @FXML private TableColumn<studentAppearRowModel, Integer> colNo;
    @FXML private TableColumn<studentAppearRowModel, String> colName;
    @FXML private TableColumn<studentAppearRowModel, String> colEmail;
    @FXML private TableColumn<studentAppearRowModel, Date> colDob;

    private final ObservableList<studentAppearRowModel> data = FXCollections.observableArrayList();
    private final studentDAO studentDao = new studentDAO();

    @FXML
    public void initialize() {

        studentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        String teacherName = TeacherSession.getTeacherName();
        lblUser.setText("Welcome " + teacherName);
        lblAvatar.setText(teacherNavController.getAvatarLetter(teacherName));

        colNo.setCellValueFactory(new PropertyValueFactory<>("no"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDob.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));

        colDob.setCellFactory(col -> new TableCell<>() {
            private final SimpleDateFormat fmt = new SimpleDateFormat("dd-MM-yyyy");

            @Override
            protected void updateItem(Date item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("");
                } else {
                    setText(fmt.format(item));
                }
            }
        });

        studentTable.setItems(data);

        loadStudentsByYear(1);
    }

    private void loadStudentsByYear(int year) {
        try {
            int teacherId = TeacherSession.getTeacherId();

            List<studentAppearRowModel> rows = studentDao.getStudentsByTeacherSubjectAndYear(teacherId, year);

            data.setAll(rows);
            lblSelectedYear.setText("Selected Year: " + myExamsController.formatYear(year));

            if (rows.isEmpty()) {
                lblStatus.setText("No students found for " + myExamsController.formatYear(year) + ".");
            } else {
                lblStatus.setText("");
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblStatus.setText("Failed to load students.");
        }
    }

    @FXML
    public void onYear1(ActionEvent event) {
        loadStudentsByYear(1);
    }

    @FXML
    public void onYear2(ActionEvent event) {
        loadStudentsByYear(2);
    }

    @FXML
    public void onYear3(ActionEvent event) {
        loadStudentsByYear(3);
    }

    @FXML
    public void onYear4(ActionEvent event) {
        loadStudentsByYear(4);
    }

    @FXML
    public void onYear5(ActionEvent event) {
        loadStudentsByYear(5);
    }

    @FXML
    public void onDashboard(ActionEvent event) {
        switchscene.change(event, "teacher_dashboard.fxml");
    }

    @FXML
    public void onLogout(ActionEvent event) {
        TeacherSession.clear();
        switchscene.change(event, "home.fxml");
    }

    public void onShowChart(ActionEvent event) {
        switchscene.change(event,"students_appeared_chart.fxml");
    }

    public void onRefresh(ActionEvent event) {
        loadStudentsByYear(1);
    }
}