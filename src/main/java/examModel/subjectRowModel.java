package examModel;

public class subjectRowModel {

    private int no;
    private int id;
    private int courseId;
    private String courseName;
    private String name;
    private int teacherId;

    public subjectRowModel() {}

    public subjectRowModel(int no, int id, int courseId, String courseName, String name, int teacherId) {
        this.no = no;
        this.id = id;
        this.courseId = courseId;
        this.courseName = courseName;
        this.name = name;
        this.teacherId = teacherId;
    }

    public int getNo() {
        return no;
    }

    public void setNo(int no) {
        this.no = no;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }
}