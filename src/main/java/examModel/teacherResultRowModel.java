package examModel;

public class teacherResultRowModel {

    private final int studentId;
    private final String studentName;
    private final String email;
    private final int mark;
    private final int wrong;
    private final String percentage;
    private final String grade;

    private final String department;
    private final int year;
    private final String subjectName;
    private final String examTitle;

    public teacherResultRowModel(int studentId, String studentName, String email, int mark, int wrong, String percentage, String grade) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.mark = mark;
        this.wrong = wrong;
        this.percentage = percentage;
        this.grade = grade;
        this.department = "";
        this.year = 0;
        this.subjectName = "";
        this.examTitle = "";
    }

    public teacherResultRowModel(int studentId, String studentName, String email, String department, int year, String subjectName, String examTitle, int mark, int wrong, String percentage, String grade) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.department = department;
        this.year = year;
        this.subjectName = subjectName;
        this.examTitle = examTitle;
        this.mark = mark;
        this.wrong = wrong;
        this.percentage = percentage;
        this.grade = grade;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getEmail() {
        return email;
    }

    public int getMark() {
        return mark;
    }

    public int getWrong() {
        return wrong;
    }

    public String getPercentage() {
        return percentage;
    }

    public String getGrade() {
        return grade;
    }

    public String getDepartment() {
        return department == null || department.isBlank() ? "-" : department;
    }

    public String getYear() {
        switch (year) {
            case 1: return "1st Year";
            case 2: return "2nd Year";
            case 3: return "3rd Year";
            case 4: return "4th Year";
            default: return year <= 0 ? "-" : year + "th Year";
        }
    }

    public String getSubjectName() {
        return subjectName == null || subjectName.isBlank() ? "-" : subjectName;
    }

    public String getExamTitle() {
        return examTitle == null || examTitle.isBlank() ? "-" : examTitle;
    }
}