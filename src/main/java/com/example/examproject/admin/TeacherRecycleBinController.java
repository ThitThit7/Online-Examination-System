package com.example.examproject.admin;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examDAO.teacherDAO;
import examDAO.courseDAO;
import examDAO.subjectDAO;
import examModel.teacherModel;
import examModel.courseModel;
import examModel.subjectModel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.util.HashMap;
import java.util.Map;

public class TeacherRecycleBinController {

    @FXML private TableView<teacherModel> teacherTable;

    @FXML private TableColumn<teacherModel, Integer> colId;
    @FXML private TableColumn<teacherModel, String> colName;
    @FXML private TableColumn<teacherModel, String> colEmail;

    @FXML private TableColumn<teacherModel, String> colDepartment;
    @FXML private TableColumn<teacherModel, String> colSubject;

    @FXML private TableColumn<teacherModel, String> colRegisterDate;
    @FXML private TableColumn<teacherModel, String> colDeleteDate;

    @FXML private TableColumn<teacherModel, Void> colAction;
    @FXML private ComboBox<String> departmentFilter;

    @FXML private TextField searchField;

    private final teacherDAO teacherDao = new teacherDAO();
    private final courseDAO courseDao = new courseDAO();
    private final subjectDAO subjectDao = new subjectDAO();

    private final ObservableList<teacherModel> data = FXCollections.observableArrayList();
    private FilteredList<teacherModel> filteredData;

    private final Map<Integer, String> courseNameMap = new HashMap<>();
    private final Map<Integer, String> subjectNameMap = new HashMap<>();

    @FXML
    public void initialize() {

        teacherTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadCourseCache();
        loadSubjectCache();

        colId.setCellValueFactory(new PropertyValueFactory<>("teacherId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));

        colDepartment.setCellValueFactory(cd ->
                new SimpleStringProperty(courseIdToName(cd.getValue().getCourseId()))
        );

        colSubject.setCellValueFactory(cd ->
                new SimpleStringProperty(subjectIdToName(cd.getValue().getSubjectId()))
        );

        colRegisterDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getRegisterDate()))
        );

        colDeleteDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getDeleteDate()))
        );

        setupRestoreButton();

        loadDeletedTeachers();

        filteredData = new FilteredList<>(data, p -> true);
        SortedList<teacherModel> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(teacherTable.comparatorProperty());
        teacherTable.setItems(sortedData);

        setupSearch();
    }

    private void loadDeletedTeachers() {
        data.clear();
        data.addAll(teacherDao.getDeletedTeachers());
        teacherTable.setItems(data);
    }

    // search
    private void setupSearch() {
        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        }
    }

    private void applyFilter() {

        String q = searchField.getText() == null ? "" : searchField.getText().toLowerCase();

        filteredData.setPredicate(t -> {if (q.isEmpty()) return true;
            return safe(t.getName()).contains(q) ||
            safe(t.getEmail()).contains(q) ||
            safe(t.getStatus()).contains(q) ||
            courseIdToName(t.getCourseId()).toLowerCase().contains(q) ||
            subjectIdToName(t.getSubjectId()).toLowerCase().contains(q);
        });
    }

    //restore btn
    private void setupRestoreButton() {

        colAction.setCellFactory(col -> new TableCell<>() {

            private final Button btnRestore = new Button("♻️ Restore");

            {
                btnRestore.getStyleClass().add("restore-button");

                btnRestore.setOnAction(e -> {
                    teacherModel t = getTableView().getItems().get(getIndex());

                    boolean ok = switchscene.confirmRestore(
                            btnRestore,
                            "Are you sure you want to restore teacher: " + t.getName() + " ?"
                    );

                    if (ok) {
                        teacherDao.restoreTeacher(t.getTeacherId());
                        data.remove(t); // instant remove from UI
                    }
                });
            }

            private final HBox pane = new HBox(10, btnRestore);

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    private void loadCourseCache() {
        courseNameMap.clear();
        for (courseModel c : courseDao.getAllCourses()) {
            courseNameMap.put(c.getId(), c.getName());
        }
    }

    private void loadSubjectCache() {
        subjectNameMap.clear();
        for (subjectModel s : subjectDao.getAllSubjects()) {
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
        return s == null ? "" : s.toLowerCase();
    }

    public void onDashboard(ActionEvent e) {
        switchscene.change(e, "admin_dashboard.fxml");
    }

    public void onLogout(ActionEvent e) {
        switchscene.change(e, "home.fxml");
    }

    public void onBack(ActionEvent e) {
        switchscene.change(e, "teacher_list.fxml");
    }

    @FXML
    private void handleClear() {
        searchField.clear();
        departmentFilter.setValue(null);
        loadDeletedTeachers();
    }
}