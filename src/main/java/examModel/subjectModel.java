package examModel;

public class subjectModel {

    private int id;
    private int courseId;
    private String courseName;
    private String name;
    private Integer teacherId;

    public subjectModel() {}

    public subjectModel(int id, int courseId, String courseName, String name, Integer teacherId) {
        this.id = id;
        this.courseId = courseId;
        this.courseName = courseName;
        this.name = name;
        this.teacherId = teacherId;
    }

    public int getId() { return id; }
    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public String getName() { return name; }
    public Integer getTeacherId() { return teacherId; }

    public void setId(int id) { this.id = id; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public void setName(String name) { this.name = name; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    @Override
    public String toString() {
        return name;
    }
}
