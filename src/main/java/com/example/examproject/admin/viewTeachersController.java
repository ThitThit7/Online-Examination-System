package com.example.examproject.admin;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examDAO.courseDAO;
import examDAO.subjectDAO;
import examDAO.teacherRegDAO;
import examModel.*;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class viewTeachersController {

    @FXML private TableView<teacherRowModel> teacherTable;
    @FXML private TableColumn<teacherRowModel, Void> colActions;
    @FXML private TableColumn<teacherRowModel, Integer> colNo;
    @FXML private TableColumn<teacherRowModel, String> colName;
    @FXML private TableColumn<teacherRowModel, String> colEmail;
    @FXML private TableColumn<teacherRowModel, String> colDepartment;
    @FXML private TableColumn<teacherRowModel, String> colSubject;
    @FXML private TableColumn<teacherRowModel, String> colStatus;
    @FXML private TableColumn<teacherRowModel, String> colRegisterDate;

    private final ObservableList<teacherRowModel> data = FXCollections.observableArrayList();

    private final teacherRegDAO regDao = new teacherRegDAO();
    private final courseDAO courseDao = new courseDAO();
    private final subjectDAO subjectDao = new subjectDAO();

    private final Map<Integer, String> courseNameMap = new HashMap<>();
    private final Map<Integer, String> subjectNameMap = new HashMap<>();

    @FXML
    public void initialize() {
        teacherTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colNo.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        colSubject.setCellValueFactory(new PropertyValueFactory<>("subject"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colRegisterDate.setCellValueFactory(new PropertyValueFactory<>("registerDate"));
        colRegisterDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getRegisterDate()))
        );

        colNo.setCellFactory(column -> new TableCell<teacherRowModel, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else if (item == -1) {
                    setText("-");   // pending teachers
                } else {
                    setText(String.valueOf(item));  // update teachers
                }
            }
        });

        teacherTable.setItems(data);

        loadCourse();
        loadSubject();
        setupActionColumn();
        loadTeachers();
    }

    private void loadCourse() {
        courseNameMap.clear();
        List<courseModel> courses = courseDao.getAllCourses();
        for (courseModel c : courses) {
            courseNameMap.put(c.getId(), c.getName());
        }
    }

    private void loadSubject() {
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
                    teacherRowModel row = getTableView().getItems().get(getIndex());
                    onApprove(row);
                });

                btnReject.setOnAction(e -> {
                    teacherRowModel row = getTableView().getItems().get(getIndex());
                    onReject(row);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }

                teacherRowModel row = getTableView().getItems().get(getIndex());
                String status = row.getStatus() == null ? "" : row.getStatus().trim().toUpperCase();

                if ("PENDING".equals(status) || "UPDATE".equals(status)) {
                    setGraphic(box);
                } else {
                    setGraphic(null);
                }
            }
        });
    }

    private void onApprove(teacherRowModel row) {
        boolean confirm = switchscene.confirmApprove(
                teacherTable,
                "Are you sure you want to approve this teacher?"
        );

        if (!confirm) return;

        String status = row.getStatus() == null ? "" : row.getStatus().trim().toUpperCase();
        boolean ok = false;

        if ("PENDING".equals(status)) {
            ok = regDao.approveTeacher(row.getName());
        } else if ("UPDATE".equals(status)) {
            ok = regDao.approveTeacherProfileUpdate(row.getName());
        }

        if (ok) {
            row.setStatus("APPROVED");
            teacherTable.refresh();
        }
    }

    private void onReject(teacherRowModel row) {
        boolean confirm = switchscene.confirmDelete(
                teacherTable,
                "Are you sure you want to reject this teacher?"
        );

        if (!confirm) return;

        String status = row.getStatus() == null ? "" : row.getStatus().trim().toUpperCase();
        boolean ok = false;

        if ("PENDING".equals(status)) {
            ok = regDao.rejectTeacher(row.getName());
        } else if ("UPDATE".equals(status)) {
            ok = regDao.rejectTeacherProfileUpdate(row.getName());
        }

        if (ok) {
            row.setStatus("REJECTED");
            teacherTable.refresh();
        }
    }

    private void loadTeachers() {
        data.clear();

        List<teacherRegModel> allRequests = new ArrayList<>();

        List<teacherRegModel> pendingList = regDao.getAllPendingTeachers();
        List<teacherRegModel> updateList = regDao.getAllPendingTeacherUpdateRequests();

        if (pendingList != null) {
            allRequests.addAll(pendingList);
        }

        if (updateList != null) {
            allRequests.addAll(updateList);
        }

        for (teacherRegModel t : allRequests) {

            String courseName = courseIdToName(t.getCourseId());
            String subjectName = subjectIdToName(t.getSubjectId());

            int displayId;

            if ("PENDING".equalsIgnoreCase(t.getStatus())) {
                displayId = -1;   // pending → "-"
            } else if ("UPDATE".equalsIgnoreCase(t.getStatus())) {
                displayId = t.getTeacherId();   //update → existing teacher id
            } else {
                displayId = -1;
            }

            teacherRowModel row = new teacherRowModel(
                    displayId,
                    t.getName(),
                    t.getEmail(),
                    courseName,
                    subjectName,
                    t.getStatus(),
                    t.getRegisterDate()
            );

            data.add(row);
        }

        teacherTable.setItems(data);
    }
}