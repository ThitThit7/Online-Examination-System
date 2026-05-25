package com.example.examproject.admin;

import com.example.examproject.switchscene;
import examDAO.courseDAO;
import examDAO.subjectDAO;
import examModel.courseModel;
import examModel.subjectModel;
import examModel.subjectRowModel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class manageDepartmentController {

    @FXML private TextField txtCourse;
    @FXML private Button btnAddCourse;

    @FXML private TableView<courseModel> courseTable;
    @FXML private TableColumn<courseModel, Integer> colCourseNo;
    @FXML private TableColumn<courseModel, String> colCourseName;
    @FXML private TableColumn<courseModel, Void> colCourseActions;

    @FXML private ComboBox<courseModel> comboCourse;
    @FXML private TextField txtSubject;
    @FXML private Button btnAddSubject;

    @FXML private TableView<subjectRowModel> subjectTable;
    @FXML private TableColumn<subjectRowModel, Integer> colSubNo;
    @FXML private TableColumn<subjectRowModel, String> colSubName;
    @FXML private TableColumn<subjectRowModel, String> colSubCourse;
    @FXML private TableColumn<subjectRowModel, Void> colSubActions;

    private final ObservableList<courseModel> courseData = FXCollections.observableArrayList();
    private final ObservableList<subjectRowModel> subjectData = FXCollections.observableArrayList();

    private final courseDAO courseDao = new courseDAO();
    private final subjectDAO subjectDao = new subjectDAO();

    @FXML
    public void initialize() {

        colCourseNo.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0) {
                    setText(null);
                } else {
                    setText(String.valueOf(getIndex() + 1));
                }
            }
        });

        colCourseName.setCellValueFactory(new PropertyValueFactory<>("name"));
        courseTable.setItems(courseData);
        setupCourseDeleteColumn();

        colSubNo.setCellValueFactory(new PropertyValueFactory<>("no"));
        colSubName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSubCourse.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        subjectTable.setItems(subjectData);
        setupSubjectDeleteColumn();

        // Combo name
        comboCourse.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(courseModel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName());
            }
        });
        comboCourse.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(courseModel item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName());
            }
        });

        loadCourses();

        // When select department changes, refresh subjects table
        comboCourse.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                loadSubjectsByCourse(newV.getId(), newV.getName());
            } else {
                subjectData.clear();
            }
        });

        // Button actions
        btnAddCourse.setOnAction(e -> onAddCourse());
        btnAddSubject.setOnAction(e -> onAddSubject());
    }

    //course into table and combo
    private void loadCourses() {
        courseData.clear(); //not to duplicate

        List<courseModel> list = courseDao.getAllCourses();
        courseData.addAll(list);

        comboCourse.setItems(courseData);
        comboCourse.getSelectionModel().clearSelection();
        comboCourse.setValue(null);
        comboCourse.setPromptText("---Select Department---");
    }

    //subject by department
    private void loadSubjectsByCourse(int courseId, String courseName) {
        subjectData.clear();

        List<subjectModel> sub = subjectDao.getAllSubjects();
        int no = 1;

        for (subjectModel s : sub) {
            if (s.getCourseId() == courseId) {  //filter by department
                subjectData.add(new subjectRowModel(
                        no++,
                        s.getId(),
                        s.getCourseId(),
                        courseName,
                        s.getName(),
                        s.getTeacherId()
                ));
            }
        }
    }

    private void onAddCourse() {
        String name = txtCourse.getText() == null ? "" : txtCourse.getText().trim();
        if (name.isEmpty()) {
            alert(comboCourse, "Validation", "Enter Department name!");
            return;
        }

        if ( courseDao.addCourse(new courseModel(name))) {
            txtCourse.clear();
            loadCourses();
        } else {
            alert(comboCourse, "Error", "Add Department failed!");
        }
    }


    private void onAddSubject() {
        //select department
        courseModel selected = comboCourse.getValue();
        if (selected == null) {
            alert(comboCourse, "Validation", "Please select Department first!");
            return;
        }

        String subjectName = txtSubject.getText() == null ? "" : txtSubject.getText().trim();
        if (subjectName.isEmpty()) {
            alert(comboCourse, "Validation", "Enter Subject name!");
            return;
        }

        subjectModel s = new subjectModel();
        s.setCourseId(selected.getId());
        s.setName(subjectName);

        //default,don't know who
        s.setTeacherId(null);

        if (subjectDao.addSubject(s)) {
            txtSubject.clear();
            loadSubjectsByCourse(selected.getId(), selected.getName());
        } else {
            alert(comboCourse,"Error", "Add Subject failed!");
        }
    }

    //delete btn on department column
    private void setupCourseDeleteColumn() {
        colCourseActions.setCellFactory(col -> new TableCell<>() {
            Button btnDel = new Button("🗑");
            HBox box = new HBox(btnDel);

            {
                box.setStyle("-fx-alignment: center;");
                btnDel.setOnAction(e -> {
                    courseModel row = getTableView().getItems().get(getIndex());
                    deleteCourse(row);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void deleteCourse(courseModel row) {
        if (!switchscene.confirmDelete(comboCourse, "Delete Department: " + row.getName())) {
            return;
        }

        //check FK usage
        if (!courseDao.canDeleteCourse(row.getId())) {
            alert(comboCourse,"Warning", "Cannot delete. This course is already used by students, teachers or subjects.");
            return;
        }

        //delete
        if (courseDao.deleteCourse(row.getId())) {
            loadCourses();

            if (comboCourse.getValue() != null &&
                    comboCourse.getValue().getId() == row.getId()) {
                comboCourse.getSelectionModel().clearSelection();
            }

            subjectData.clear();

        } else {
            alert(comboCourse, "Error", "Delete failed!");
        }
        }


    //delete btn on subject column
    private void setupSubjectDeleteColumn() {
        colSubActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnDel = new Button("🗑");
            private final HBox box = new HBox(btnDel);

            {
                box.setStyle("-fx-alignment: center;");
                btnDel.setOnAction(e -> {subjectRowModel row = getTableView().getItems().get(getIndex());
                    deleteSubject(row);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void deleteSubject(subjectRowModel row) {
        if (!switchscene.confirmDelete(comboCourse, "Delete Subject: " + row.getName() + " ?")) return;

        boolean ok = subjectDao.deleteSubject(row.getId());
        if (ok) {
            courseModel selected = comboCourse.getValue();
            if (selected != null) {
                loadSubjectsByCourse(selected.getId(), selected.getName());
            }
        } else {
            alert(comboCourse, "Error", "Delete Subject failed!");
        }
    }

    //alert
    private void alert(javafx.scene.Node ownerNode, String title, String msg) {
        Stage owner = (Stage) ownerNode.getScene().getWindow();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);

        alert.initOwner(owner);
        alert.initModality(Modality.WINDOW_MODAL);

        alert.showAndWait();

        owner.toFront();
        owner.requestFocus();
    }

}