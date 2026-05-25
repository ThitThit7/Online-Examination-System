package examModel;

import java.sql.Date;
import java.sql.Timestamp;

public class teacherModel {
    int teacherId;
    String name;
    String email;
    String password;
    String status;
    int courseId;
    int subjectId;
    String department;
    String subject;
    String subjectName;
    String departmentName;
    Date registerDate;
    Date deleteDate;

    public teacherModel(int teacherId,String name, String email, String password, String status, int courseId, int subjectId) {
        this.teacherId = teacherId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.status = status;
        this.courseId = courseId;
        this.subjectId = subjectId;
    }

    public teacherModel(int teacherId,String name, String email, String password, String status, int courseId, int subjectId,Date registerDate,Date deleteDate) {
        this.teacherId = teacherId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.status = status;
        this.courseId = courseId;
        this.subjectId = subjectId;
        this.registerDate = registerDate;
        this.deleteDate = deleteDate;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public  teacherModel(){}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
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
}

