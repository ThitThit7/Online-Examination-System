package com.example.examproject.admin;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examDAO.courseDAO;
import examDAO.studentRegDAO;
import examModel.studentModel;
import examModel.studentRegModel;
import examModel.studentRowModel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class viewStudentsController {

    @FXML private TableView<studentRowModel> studentTable;
    @FXML private TableColumn<studentRowModel, Void> colActions;
    @FXML private TableColumn<studentRowModel, Integer> colNo;
    @FXML private TableColumn<studentRowModel, String> colName;
    @FXML private TableColumn<studentRowModel, String> colEmail;
    @FXML private TableColumn<studentRowModel, String> colDepartment;
    @FXML private TableColumn<studentRowModel, String> colYear;
    @FXML private TableColumn<studentRowModel, String> colDob;
    @FXML private TableColumn<studentRowModel, String> colRegisterDate;
    @FXML private TableColumn<studentRowModel, String> colStatus;
    @FXML private TableColumn<studentRowModel, String> colSubject;

    private final ObservableList<studentRowModel> data = FXCollections.observableArrayList();
    private final studentRegDAO regDao = new studentRegDAO();
    private final courseDAO courseDao = new courseDAO();

    @FXML
    public void initialize() {
        studentTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        colNo.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        colSubject.setCellValueFactory(new PropertyValueFactory<>("subject"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colDob.setCellValueFactory(new PropertyValueFactory<>("date_of_birth"));
        colDob.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getDate_of_birth()))
        );

        colRegisterDate.setCellValueFactory(new PropertyValueFactory<>("registerDate"));
        colRegisterDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getRegisterDate()))
        );

        colNo.setCellFactory(column -> new TableCell<studentRowModel, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else if (item == -1) {
                    setText("-");  //pending students
                } else {
                    setText(String.valueOf(item));  // update students
                }
            }
        });

        studentTable.setItems(data);

        setupActionColumn();
        loadStudents();
    }

    private void setupActionColumn() {
        colActions.setCellFactory(col -> new TableCell<>() {

            private final Button btnApprove = new Button("Approve");
            private final Button btnReject = new Button("Reject");
            private final HBox box = new HBox(1, btnApprove, btnReject);

            {
                box.setStyle("-fx-alignment: CENTER;");
                btnApprove.getStyleClass().add("btn-approve");
                btnReject.getStyleClass().add("btn-reject");

                btnApprove.setOnAction(e -> {
                    studentRowModel row = getTableView().getItems().get(getIndex());
                    onApprove(row);
                });

                btnReject.setOnAction(e -> {
                    studentRowModel row = getTableView().getItems().get(getIndex());
                    onReject(row);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getIndex() >= getTableView().getItems().size()) {setGraphic(null);
                    return;
                }

                studentRowModel row = getTableView().getItems().get(getIndex());
                String status = row.getStatus() == null ? "" : row.getStatus().trim().toUpperCase();

                if ("PENDING".equals(status) || "UPDATE".equals(status)) {
                    setGraphic(box);
                } else {
                    setGraphic(null);
                }
            }
        });
    }

    private void onApprove(studentRowModel row) {
        boolean confirm = switchscene.confirmApprove(studentTable, "Are you sure you want to approve this student?");
        if (!confirm) return;

        String status = row.getStatus() == null ? "" : row.getStatus().toUpperCase();
        boolean ok = false;

        if ("PENDING".equals(status)) {
            ok = regDao.approveStudent(row.getName());
        } else if ("UPDATE".equals(status)) {
            ok = regDao.approveStudentProfileUpdate(row.getName());
        }

        if (ok) {
            row.setStatus("APPROVED");
            studentTable.refresh();
        }
    }

    private void onReject(studentRowModel row) {
        boolean confirm = switchscene.confirmDelete(studentTable, "Are you sure you want to reject this student?");
        if (!confirm) return;

        String status = row.getStatus() == null ? "" : row.getStatus().toUpperCase();
        boolean ok = false;

        if ("PENDING".equals(status)) {
            ok = regDao.delete(row.getName());
        } else if ("UPDATE".equals(status)) {
            ok = regDao.rejectStudentProfileUpdate(row.getName());
        }

        if (ok) {
            row.setStatus("REJECTED");
            studentTable.refresh();
        }
    }

    private void loadStudents() {
        data.clear();

        List<studentRegModel> allRequests = new ArrayList<>();
        List<studentRegModel> pendingList = regDao.getAllPendingStudents();
        List<studentRegModel> updateList = regDao.getAllPendingUpdateRequests();

        if (pendingList != null) {
            allRequests.addAll(pendingList);
        }

        if (updateList != null) {
            allRequests.addAll(updateList);
        }

        for (studentRegModel s : allRequests) {
            String dept = courseIdToName(s.getCourseId());
            String subjects = "";
            String status = s.getStatus() == null ? "" : s.getStatus().trim().toUpperCase();

            int displayId;

            if ("PENDING".equals(status)) {
                displayId = -1;
                subjects = regDao.getSubjectsByRegistrationId(s.getId());
            } else if ("UPDATE".equals(status)) {
                displayId = s.getStudentId();
                subjects = regDao.getSubjectsByStudentId(s.getStudentId());
            } else {
                displayId = -1;
            }

            studentRowModel row = new studentRowModel(
                    displayId,
                    s.getName(),
                    s.getEmail(),
                    dept,
                    s.getDate_of_birth(),
                    s.getStatus(),
                    s.getYear(),
                    subjects,
                    s.getRegisterDate()
            );

            data.add(row);
        }

        studentTable.setItems(data);
    }

    private String courseIdToName(int id) {
        return courseDao.getCourseNameById(id);
    }
}