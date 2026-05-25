package examModel;

import java.sql.Date;

public class studentModel {

    private int studentId;
    private String name;
    private String email;
    private String password;
    private int courseId;
    private String status;
    private Date date_of_birth;
    private String year;
    private String department;
    private String subject;
    private Date registerDate;
    private Date deleteDate;

    public studentModel(int studentId, String name, String email,
                        int courseId, String status, Date date_of_birth,Date registerDate, String year
                        ) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.courseId = courseId;
        this.status = status;
        this.date_of_birth = date_of_birth;
        this.year = year;
        this.registerDate = registerDate;
    }

    public studentModel(int studentId, String name, String email,
                        int courseId, String status, Date date_of_birth,Date registerDate, Date deleteDate, String year
    ) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.courseId = courseId;
        this.status = status;
        this.date_of_birth = date_of_birth;
        this.year = year;
        this.registerDate = registerDate;
        this.deleteDate = deleteDate;
    }

    public studentModel() {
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

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getDate_of_birth() { return date_of_birth; }
    public void setDate_of_birth(Date date_of_birth) { this.date_of_birth = date_of_birth; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}