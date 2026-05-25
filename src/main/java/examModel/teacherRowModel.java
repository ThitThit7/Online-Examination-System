package examModel;

import java.sql.Date;

public class teacherRowModel {

    private int id;
    private String name;
    private String email;
    private String department;
    private String subject;
    private String status;
    private Date registerDate;
    private Date deleteDate;
    private int regId;
    private int teacherId;

    public teacherRowModel(int id, String name, String email, String department, String subject, String status,Date registerDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.subject = subject;
        this.status = status;
        this.registerDate = registerDate;
    }

    public teacherRowModel(int id, String name, String email, String department, String subject, String status, Date registerDate,Date deleteDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.subject = subject;
        this.status = status;
        this.registerDate = registerDate;
        this.deleteDate = deleteDate;
    }


    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getSubject() { return subject; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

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

    public int getRegId() {
        return regId;
    }

    public void setRegId(int regId) {
        this.regId = regId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }
}