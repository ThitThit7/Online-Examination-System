module com.example.examproject {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires java.sql;
    requires java.desktop;
    requires org.apache.pdfbox;
    requires jakarta.mail;
    requires jbcrypt;

    opens com.example.examproject to javafx.fxml;
    opens examModel to javafx.base;

    exports com.example.examproject;
    exports com.example.examproject.admin;
    opens com.example.examproject.admin to javafx.fxml;
    exports com.example.examproject.teacher;
    exports com.example.examproject.student;
    opens com.example.examproject.student to javafx.base, javafx.fxml;
    opens com.example.examproject.teacher to javafx.base, javafx.fxml;
    exports com.example.examproject.common;
    opens com.example.examproject.common to javafx.fxml;
}