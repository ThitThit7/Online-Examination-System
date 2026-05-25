package com.example.examproject.admin;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examDAO.courseDAO;
import examDAO.subjectDAO;
import examDAO.teacherDAO;
import examModel.courseModel;
import examModel.subjectModel;
import examModel.teacherModel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class teacherListController {

    @FXML private TableView<teacherModel> teacherTable;

    @FXML private TableColumn<teacherModel, Integer> colNo;
    @FXML private TableColumn<teacherModel, String> colName;
    @FXML private TableColumn<teacherModel, String> colEmail;
    @FXML private TableColumn<teacherModel, String> colCourse;
    @FXML private TableColumn<teacherModel, String> colSubject;
    @FXML private TableColumn<teacherModel, String> colRegisterDate;
    @FXML private TableColumn<teacherModel, String> colStatus;
    @FXML private TableColumn<teacherModel, Void> colActions;

    @FXML private TextField txtSearch;

    private final teacherDAO teacherDao = new teacherDAO();
    private final courseDAO courseDao = new courseDAO();
    private final subjectDAO subjectDao = new subjectDAO();

    private final ObservableList<teacherModel> data = FXCollections.observableArrayList();
    private FilteredList<teacherModel> filteredData;

    private final Map<Integer, String> courseNameMap = new HashMap<>();
    private final Map<Integer, String> subjectNameMap = new HashMap<>();

    @FXML
    public void initialize() throws SQLException {

        teacherTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadCourseCache();
        loadSubjectCache();

        colNo.setCellValueFactory(new PropertyValueFactory<>("teacherId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        colCourse.setCellValueFactory(cd ->
                new SimpleStringProperty(courseIdToName(cd.getValue().getCourseId()))
        );

        colSubject.setCellValueFactory(cd ->
                new SimpleStringProperty(subjectIdToName(cd.getValue().getSubjectId()))
        );

        colRegisterDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getRegisterDate()))
        );

        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupDeleteColumn();

        loadTeachers();

        // Search + Filter
        filteredData = new FilteredList<>(data, p -> true);
        // sorting
        SortedList<teacherModel> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(teacherTable.comparatorProperty());
        teacherTable.setItems(sortedData);

        setupFilters();
        applyFilters();
    }

    // Listen for user typing in the search field
    public void setupFilters() {
        if (txtSearch != null) {
            txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }
    }

    // Apply search filters
    private void applyFilters() {
        String q = txtSearch == null || txtSearch.getText() == null
                ? ""
                : txtSearch.getText().trim().toLowerCase();

        filteredData.setPredicate(t -> {
            if (q.isEmpty())
                return true;

            String name = safe(t.getName());
            String email = safe(t.getEmail());
            String status = safe(t.getStatus());
            String courseName = safe(courseIdToName(t.getCourseId()));
            String subjectName = safe(subjectIdToName(t.getSubjectId()));

            return name.contains(q) || email.contains(q) ||
            courseName.contains(q)  || subjectName.contains(q)
                    || status.contains(q);
        });
    }

    private void loadTeachers() throws SQLException {
        data.clear();

        List<teacherModel> list = teacherDao.getAllTeachers();
        data.addAll(list);
    }

    private void loadCourseCache() {
        courseNameMap.clear();
        List<courseModel> courses = courseDao.getAllCourses();
        for (courseModel c : courses) {
            courseNameMap.put(c.getId(), c.getName());
        }
    }

    private void loadSubjectCache() {
        subjectNameMap.clear();
        List<subjectModel> subjects = subjectDao.getAllSubjects();
        for (subjectModel s : subjects) {
            subjectNameMap.put(s.getId(), s.getName());
        }
    }

    private String courseIdToName(int id) {
        return courseNameMap.getOrDefault(id, "—");
    }

    private String subjectIdToName(int id) {
        return subjectNameMap.getOrDefault(id, "—");
    }

    private String safe(String s) {
        return (s == null) ? "" : s.toLowerCase();
    }

    @FXML
    public void onDashboard(ActionEvent e) {
        switchscene.change(e, "admin_dashboard.fxml");
    }

    @FXML
    public void onLogout(ActionEvent e) {
        switchscene.change(e, "home.fxml");
    }

    @FXML
    public void onRefresh() throws SQLException {
        loadCourseCache();
        loadSubjectCache();
        loadTeachers();
        teacherTable.refresh();
    }

    @FXML
    public void onClearSearch() {
        if (txtSearch != null)
            txtSearch.clear();
    }

    private void setupDeleteColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {

            private final Button btnDelete = new Button("\uD83D\uDDD1 Delete");

            {
                btnDelete.getStyleClass().add("delete-button");

                btnDelete.setOnAction(e -> {
                    teacherModel teacher = getTableView().getItems().get(getIndex());

                    if (!switchscene.confirmDelete(getTableView(), "Are you sure you want to restore delete teacher: " + teacher.getName() + " ?"))
                        return;

                    try {
                        if (teacherDao.deleteTeacher(teacher.getTeacherId())) {
                            data.remove(teacher);
                        } else {
                            new Alert(Alert.AlertType.ERROR, "Delete failed!").showAndWait();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        new Alert(Alert.AlertType.ERROR, "Delete error!").showAndWait();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnDelete);
            }
        });
    }

    public void openRecycleBin(ActionEvent event) {
        switchscene.change(event,"teacher_recycle_bin.fxml");
    }

}