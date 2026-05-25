package com.example.examproject.admin;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examModel.studentModel;
import examDAO.studentDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.text.SimpleDateFormat;
import java.sql.Date;

public class StudentRecycleBinController {

    @FXML private TableView<studentModel> table;

    @FXML private TableColumn<studentModel, Integer> colId;
    @FXML private TableColumn<studentModel, String> colName;
    @FXML private TableColumn<studentModel, String> colEmail;
    @FXML private TableColumn<studentModel, String> colYear;
    @FXML private TableColumn<studentModel, String> colDob;
    @FXML private TableColumn<studentModel, Void> colAction;

    @FXML private TableColumn<studentModel, String> colRegisterDate;
    @FXML private TableColumn<studentModel, String> colDeleteDate;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> yearFilter;

    private final studentDAO StudentDao = new studentDAO();

    private ObservableList<studentModel> list = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colDob.setCellValueFactory(new PropertyValueFactory<>("date_of_birth"));
        colDob.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getDate_of_birth()))
        );

        colRegisterDate.setCellValueFactory(new PropertyValueFactory<>("registerDate"));
        colRegisterDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getRegisterDate()))
        );

        colDeleteDate.setCellValueFactory(new PropertyValueFactory<>("deleteDate"));
        colDeleteDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getRegisterDate()))
        );

        loadDeletedStudents();
        setupRestoreButton();
        setupSearch();
    }

    private void loadDeletedStudents() {
        list.clear();
        list.addAll(StudentDao.getDeletedStudents());
        table.setItems(list);
    }

    //restore btn
    private void setupRestoreButton() {
        colAction.setCellFactory(param -> new TableCell<>() {

            private final Button btnRestore = new Button("♻️ Restore");

            {
                btnRestore.getStyleClass().add("restore-button");

                btnRestore.setOnAction(e -> {
                    studentModel s = getTableView().getItems().get(getIndex());

                    boolean ok = switchscene.confirmRestore(
                            btnRestore,
                            "Are you sure you want to restore student: " + s.getName() + " ?"
                    );

                    if (ok) {
                        StudentDao.restoreStudent(s.getStudentId());
                        loadDeletedStudents(); // reload table after restore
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



    // Search + Filter
    private void setupSearch() {

        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterData());

        yearFilter.getItems().addAll("1st year", "2nd year", "3rd year", "4th year", "5th year");
        yearFilter.valueProperty().addListener((obs, oldVal, newVal) -> filterData());
    }

    private void filterData() {
        String keyword = searchField.getText().toLowerCase();
        String year = yearFilter.getValue();

        ObservableList<studentModel> filtered = FXCollections.observableArrayList();

        for (studentModel s : StudentDao.getDeletedStudents()) {
            boolean matchSearch =
                    s.getName().toLowerCase().contains(keyword) ||
                            s.getEmail().toLowerCase().contains(keyword);

            boolean matchYear = (year == null || year.isEmpty()) || s.getYear().equals(year);

            if (matchSearch && matchYear) {
                filtered.add(s);
            }
        }

        table.setItems(filtered);
    }

    // Clear Filter
    @FXML
    private void handleClear() {
        searchField.clear();
        yearFilter.setValue(null);
        loadDeletedStudents();
    }

    public void onDashboard(ActionEvent event) {
        switchscene.change(event, "admin_dashboard.fxml");
    }

    public void onLogout(ActionEvent event) {
        switchscene.change(event, "home.fxml");
    }

    public void onBack(ActionEvent event) {
        switchscene.change(event, "student_list.fxml");
    }
}