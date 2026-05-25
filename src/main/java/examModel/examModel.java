package examModel;


import java.sql.Date;

public class examModel {
    int id;
    String title;
    int teacherId;
    int courseId;
    int subjectId;
    int year;
    Date date;
    int duration;
    String status;
    int fullMark;


    public examModel(String title, int teacherId, int courseId, Date date, int duration, String status,int fullMark) {
        this.title = title;
        this.teacherId = teacherId;
        this.courseId = courseId;
        this.date = date;
        this.duration = duration;
        this.status = status;
        this.fullMark = fullMark;
    }

    public examModel(int id, String title, int teacherId, int courseId,int subjectId, int year, Date date, int duration, String status,int fullMark) {
        this.id = id;
        this.title = title;
        this.teacherId = teacherId;
        this.courseId = courseId;
        this.subjectId = subjectId;
        this.year = year;
        this.date = date;
        this.duration = duration;
        this.status = status;
        this.fullMark = fullMark;
    }

    public examModel(int id, String title, int teacherId, int courseId, Date date, int duration, String status) {
        this.id = id;
        this.title = title;
        this.teacherId = teacherId;
        this.courseId = courseId;
        this.date = date;
        this.duration = duration;
        this.status = status;
    }

    public examModel() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getFullMark() {
        return fullMark;
    }

    public void setFullMark(int fullMark) {
        this.fullMark = fullMark;
    }
}
