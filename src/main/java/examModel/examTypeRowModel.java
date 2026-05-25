package examModel;

import java.sql.Date;

public class examTypeRowModel {
    private int no;
    private int id;
    private String title;
    private String department;
    private String subject;
    private int year;
    private Date date;
    private String status;
    private String duration;
    private int subjectId;

    public examTypeRowModel(int no, int id, String title, String department, String subject, int year, Date date, String status,String duration) {
        this.no = no;
        this.id = id;
        this.title = title;
        this.department = department;
        this.subject = subject;
        this.year = year;
        this.date = date;
        this.status = status;
        this.duration = duration;
    }

    public int getNo() { return no; }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDepartment() { return department; }
    public String getSubject() { return subject; }
    public int getYear() { return year; }
    public Date getDate() { return date; }
    public String getStatus() { return status; }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNo(int no) {
        this.no = no;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }
}