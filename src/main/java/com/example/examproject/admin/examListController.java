package com.example.examproject.admin;

import com.example.examproject.DateUtil;
import com.example.examproject.switchscene;
import examDAO.examDAO;
import examModel.examRowModel;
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
import java.text.SimpleDateFormat;
import java.util.List;

public class examListController {

    @FXML private TextField txtSearch;
    @FXML private TableView<examRowModel> tblExams;

    @FXML private TableColumn<examRowModel, Integer> colNo;
    @FXML private TableColumn<examRowModel, String> colTitle;
    @FXML private TableColumn<examRowModel, String> colSubject;
    @FXML private TableColumn<examRowModel, String> colTeacher;
    @FXML private TableColumn<examRowModel, String> colYear;
    @FXML private TableColumn<examRowModel, String> colDate;

    private final ObservableList<examRowModel> data = FXCollections.observableArrayList();
    private FilteredList<examRowModel> filteredData;
    private final examDAO examDAO = new examDAO();

    @FXML
    public void initialize() {

        //resize column as table view
        tblExams.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        colNo.setCellValueFactory(new PropertyValueFactory<>("no"));
        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colSubject.setCellValueFactory(new PropertyValueFactory<>("subject"));
        colTeacher.setCellValueFactory(new PropertyValueFactory<>("teacher"));
        colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setCellValueFactory(cd ->
                new SimpleStringProperty(DateUtil.formatDate(cd.getValue().getDate()))
        );

        colYear.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String year, boolean empty) {
                super.updateItem(year, empty);
                if (empty || year == null) {
                    setText(null);
                } else {
                    setText(formatYear(Integer.parseInt(year)));
                }
            }
        });

        tblExams.setItems(data);

        loadSubmittedExams();

        // Search + Filter
        filteredData = new FilteredList<>(data, p -> true);
        // sorting
        SortedList<examRowModel> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tblExams.comparatorProperty());
        tblExams.setItems(sortedData);

        setupFilters();
        applyFilters();

    }

    //listen user typing
    public void setupFilters(){
        if (txtSearch != null) {
            txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        }
    }

    private void applyFilters(){
        String q = (txtSearch == null) ? "" : txtSearch.getText().trim().toLowerCase();

        filteredData.setPredicate(t -> {
            if (q.isEmpty())
                return true;

            String name = safe(t.getTitle());
            String subject = safe(t.getSubject());
            String teacher = safe(t.getTeacher());
            String year = safe(t.getYear());

            return name.contains(q) || subject.contains(q)
                    || teacher.contains(q) || year.contains(q);
        });
    }

    private String safe(String s) {
        return (s == null) ? "" : s.toLowerCase();
    }

    public String formatYear(int year) {

        switch (year) {
            case 1:
                return year+"st Year";
            case 2:
                return year+"nd Year";
            case 3:
                return year+"rd Year";
            default:
                return year+"th Year";
        }
    }

    private void loadSubmittedExams() {
        data.clear();
        try {
            List<examRowModel> list = examDAO.getExam();
            data.addAll(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onDashboard(ActionEvent actionEvent) {
        switchscene.change(actionEvent,"admin_dashboard.fxml");
    }

    @FXML
    public void onLogout(ActionEvent actionEvent) {
        switchscene.change(actionEvent,"home.fxml");
    }

    @FXML
    public void onClearSearch() {
        if (txtSearch != null)
            txtSearch.clear();
    }

    @FXML
    public void onRefresh() {
        loadSubmittedExams();
        tblExams.refresh();
    }
}