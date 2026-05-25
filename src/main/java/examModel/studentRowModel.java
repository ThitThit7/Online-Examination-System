package examModel;

import java.sql.Date;

public class studentRowModel {

    private int id;
    private String name;
    private String email;
    private String department;
    private String subject;
    private Date date_of_birth;
    private String status;
    private String year;
    private Date registerDate;
    private Date deleteDate;
    private int regId;
    private int studentId;

    public studentRowModel(int id, String name, String email,
                           String department, Date dob, String status,
                           String year, String subject, Date registerDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.date_of_birth = dob;
        this.status = status;
        this.year = year;
        this.subject = subject;
        this.registerDate = registerDate;
    }

    public Date getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(Date registerDate) {
        this.registerDate = registerDate;
    }

    public Date getDeleteDate() {
        return deleteDate;
    }

    public void setDeleteDate(Date deleteDate) {
        this.deleteDate = deleteDate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public Date getDate_of_birth() { return date_of_birth; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartment(String department) { this.department = department; }
    public void setDate_of_birth(Date date_of_birth) { this.date_of_birth = date_of_birth; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public int getRegId() {
        return regId;
    }

    public void setRegId(int regId) {
        this.regId = regId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
}