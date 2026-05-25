package examModel;

public class teacherPassRateRowModel {

    private int examId;
    private String examTitle;
    private String department;
    private String subject;
    private int year;
    private int totalStudents;
    private double passRate;

    public teacherPassRateRowModel(int examId, String examTitle, String department, String subject,
                                   int year, int totalStudents, double passRate) {
        this.examId = examId;
        this.examTitle = examTitle;
        this.department = department;
        this.subject = subject;
        this.year = year;
        this.totalStudents = totalStudents;
        this.passRate = passRate;
    }

    public int getExamId() {
        return examId;
    }

    public String getExamTitle() {
        return examTitle;
    }

    public String getDepartment() {
        return department;
    }

    public String getSubject() {
        return subject;
    }

    public int getYear() {
        return year;
    }

    public int getTotalStudents() {
        return totalStudents;
    }

    public double getPassRate() {
        return passRate;
    }
}