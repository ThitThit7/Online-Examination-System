package com.example.examproject.admin;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examDAO.courseDAO;
import examDAO.studentDAO;
import examDAO.subjectDAO;
import examModel.courseModel;
import examModel.studentModel;
import examModel.subjectModel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class studentListController {

    @FXML private TableView<studentModel> studentTable;

    @FXML private TableColumn<studentModel, Integer> colNo;
    @FXML private TableColumn<studentModel, String> colName;
    @FXML private TableColumn<studentModel, String> colEmail;
    @FXML private TableColumn<studentModel, String> colCourse;
    @FXML private TableColumn<studentModel, String> colSubject;
    @FXML private TableColumn<studentModel, String> colYear;
    @FXML private TableColumn<studentModel, String> colDob;
    @FXML private TableColumn<studentModel, String> colRegisterDate;
    @FXML private TableColumn<studentModel, String> colStatus;
    @FXML private TableColumn<studentModel, Void> colActions;

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> comboDepartment;
    @FXML private ComboBox<String> comboSubject;
    @FXML private ComboBox<String> comboYear;
    @FXML private Label lblFilterInfo;

    private final studentDAO dao = new studentDAO();
    private final courseDAO courseDao = new courseDAO();
    private final subjectDAO subjectDao = new subjectDAO();

    private final ObservableList<studentModel> data = FXCollections.observableArrayList();
    private FilteredList<studentModel> filteredData;

    private final Map<Integer, String> courseNameMap = new HashMap<>();

    @FXML
    public void initialize() {

        colNo.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colCourse.setCellValueFactory(cd ->
                new SimpleStringProperty(courseIdToName(cd.getValue().getCourseId()))
        );
        colSubject.setCellValueFactory(cd ->
                new SimpleStringProperty(dao.getSubjectsByStudentId(cd.getValue().getStudentId()))
        );
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));

        colDob.setCellValueFactory(new PropertyValueFactory<>("date_of_birth"));
        colDob.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getDate_of_birth()))
        );

        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Format the date for registerDate column
        colRegisterDate.setCellValueFactory(new PropertyValueFactory<>("registerDate"));
        colRegisterDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getRegisterDate()))
        );

        setupActionColumn();

        loadCourseCache();
        loadStudents();

        filteredData = new FilteredList<>(data, s -> true);
        SortedList<studentModel> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(studentTable.comparatorProperty());
        studentTable.setItems(sortedData);

        loadDepartmentCombo();
        loadSubjectComboAll();
        loadYearCombo();

        setupFilters();
        applyFilters();
    }

    // listen user typing/choose combo box
    private void setupFilters() {
        if (txtSearch != null) {
            txtSearch.textProperty().
                    addListener((obs, oldVal, newVal) -> applyFilters());
        }

        if (comboDepartment != null) {
            comboDepartment.valueProperty().addListener((obs, oldVal, newVal) -> {
                loadSubjectComboByDepartment(newVal);
                applyFilters();
            });
        }

        if (comboSubject != null) {
            comboSubject.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }

        if (comboYear != null) {
            comboYear.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }
    }

    //to search
    private void applyFilters() {
        String q = txtSearch == null || txtSearch.getText() == null
                ? ""
                : txtSearch.getText().trim().toLowerCase();

        String selectedDept = comboDepartment == null || comboDepartment.getValue() == null
                ? "All Departments"
                : comboDepartment.getValue();

        String selectedSubject = comboSubject == null || comboSubject.getValue() == null
                ? "All Subjects"
                : comboSubject.getValue();

        String selectedYear = comboYear == null || comboYear.getValue() == null
                ? "All Years"
                : comboYear.getValue();

        filteredData.setPredicate(s -> {
            String name = safe(s.getName());
            String email = safe(s.getEmail());
            String status = safe(s.getStatus());
            String courseName = safe(courseIdToName(s.getCourseId()));
            String subjects = safe(dao.getSubjectsByStudentId(s.getStudentId()));
            String year = safe(s.getYear());

            boolean matchesSearch = q.isEmpty() || name.contains(q)
                    || email.contains(q) || courseName.contains(q)
                    || subjects.contains(q) || status.contains(q)
                    || year.contains(q);

            boolean matchesDept = selectedDept.equals("All Departments")
                    || courseName.equalsIgnoreCase(selectedDept);

            boolean matchesSubject = selectedSubject.equals("All Subjects")
                    || subjects.contains(selectedSubject.toLowerCase());

            boolean matchesYear = selectedYear.equals("All Years")
                    || year.equalsIgnoreCase(selectedYear);

            return matchesSearch && matchesDept && matchesSubject && matchesYear;
        });
        updateFilterInfo();
        studentTable.refresh();
    }

    private void loadCourseCache() {
        courseNameMap.clear();
        List<courseModel> courses = courseDao.getAllCourses();
        for (courseModel c : courses) {
            courseNameMap.put(c.getId(), c.getName());
        }
    }

    private String courseIdToName(int id) {
        return courseNameMap.getOrDefault(id, "—");
    }

    private String safe(String s) {
        return s == null ? "" : s.toLowerCase();
    }

    private void loadStudents() {
        try {
            List<studentModel> list = dao.getAllStudents();
            data.setAll(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDepartmentCombo() {
        comboDepartment.getItems().clear();
        comboDepartment.getItems().add("All Departments");

        List<courseModel> courses = courseDao.getAllCourses();
        for (courseModel c : courses) {
            comboDepartment.getItems().add(c.getName());
        }

        comboDepartment.setValue("All Departments");
    }

    private void loadSubjectComboAll() {
        comboSubject.getItems().clear();
        comboSubject.getItems().add("All Subjects");

        List<subjectModel> subjects = subjectDao.getAllSubjects();
        for (subjectModel s : subjects) {
            if (!comboSubject.getItems().contains(s.getName())) {
            comboSubject.getItems().add(s.getName());
        }
        }

        comboSubject.setValue("All Subjects");
    }

    private void loadSubjectComboByDepartment(String departmentName) {
        comboSubject.getItems().clear();
        comboSubject.getItems().add("All Subjects");

        if (departmentName == null || departmentName.equals("All Departments")) {
            List<subjectModel> allSubjects = subjectDao.getAllSubjects();
            for (subjectModel s : allSubjects) {
                if (!comboSubject.getItems().contains(s.getName())) {
                    comboSubject.getItems().add(s.getName());
                }
            }
        } else { //by department
            List<subjectModel> deptSubjects = subjectDao.getSubjectsByDepartment(departmentName);
            for (subjectModel s : deptSubjects) {
                if (!comboSubject.getItems().contains(s.getName())) {
                    comboSubject.getItems().add(s.getName());
                }
            }
        }

        comboSubject.setValue("All Subjects");
    }

    private void loadYearCombo() {
        comboYear.getItems().clear();
        comboYear.getItems().addAll(
                "All Years",
                "1st year",
                "2nd year",
                "3rd year",
                "4th year",
                "5th year"
        );
        comboYear.setValue("All Years");
    }

    //to update text
    private void updateFilterInfo() {
        String dept = comboDepartment == null || comboDepartment.getValue() == null
                ? "All Departments"
                : comboDepartment.getValue();

        String subject = comboSubject == null || comboSubject.getValue() == null
                ? "All Subjects"
                : comboSubject.getValue();

        String year = comboYear == null || comboYear.getValue() == null
                ? "All Years"
                : comboYear.getValue();

        if (lblFilterInfo != null) {
            lblFilterInfo.setText(dept + " • " + subject + " • " + year);
        }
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
    public void onRefresh(ActionEvent e) {
        loadCourseCache();
        loadStudents();
        loadDepartmentCombo();
        loadSubjectComboAll();
        loadYearCombo();
        applyFilters();
    }

    @FXML
    public void onClearSearch(ActionEvent e) {
        if (txtSearch != null) {
            txtSearch.clear();
        }

        if (comboDepartment != null) {
            comboDepartment.setValue("All Departments");
        }

        if (comboSubject != null) {
            comboSubject.setValue("All Subjects");
        }

        if (comboYear != null) {
            comboYear.setValue("All Years");
        }

        applyFilters();
    }

    private void setupActionColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {

            private final Button btnView = new Button("\uD83D\uDCC4 Report");
            private final Button btnDelete = new Button("\uD83D\uDDD1 Delete");
            private final HBox box = new HBox(8, btnView, btnDelete);

            {
                box.setStyle("-fx-alignment: CENTER;");
                btnView.getStyleClass().add("view-button");
                btnDelete.getStyleClass().add("delete-button");

                btnView.setOnAction(e -> {

                    studentModel student = getTableView().getItems().get(getIndex());

                    try {
                        FXMLLoader loader = new FXMLLoader(
                                getClass().getResource("/com/example/examproject/student_report_detail.fxml")
                        );

                        Parent root = loader.load();

                        studentReportDetailController controller = loader.getController();
                        controller.setStudent(student.getStudentId());

                        Stage stage = (Stage) ((Node) e.getSource()).getScene().getWindow();
                        Scene scene = stage.getScene();

                        if (scene == null) {
                            scene = new Scene(root);
                            stage.setScene(scene);
                        } else {
                            scene.setRoot(root);
                        }

                        stage.setFullScreen(true);
                        stage.setFullScreenExitHint("");
                        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

                        stage.toFront();
                        stage.requestFocus();

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        new Alert(Alert.AlertType.ERROR, "Cannot open student report!").showAndWait();
                    }
                });


                btnDelete.setOnAction(e -> {

                    studentModel student = getTableView().getItems().get(getIndex());

                    if (!switchscene.confirmDelete(getTableView(),
                            "Are you sure you want to restore delete student " + student.getName() + " ?")) {
                        return;
                    }

                    try {
                        if (dao.deleteStudent(student.getStudentId())) {

                            // UI remove
                            data.remove(student);

                            // refresh filter
                            applyFilters();


                        } else {
                            new Alert(Alert.AlertType.ERROR,
                                    "Delete failed!").showAndWait();
                        }

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        new Alert(Alert.AlertType.ERROR,
                                "Delete error!").showAndWait();
                    }
                });


            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    public void openRecycleBin(ActionEvent event) {
        switchscene.change(event,"student_recycle_bin.fxml");
    }
}