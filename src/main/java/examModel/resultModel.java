package examModel;

import java.sql.Date;

public class resultModel {
    int id;
    int examId;
    int studentId;
    String mark;
    Date date;

    public resultModel(int examId, int studentId, String mark) {
        this.examId = examId;
        this.studentId = studentId;
        this.mark = mark;
    }

    public resultModel() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getMark() {
        return mark;
    }

    public void setMark(String mark) {
        this.mark = mark;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }
}
