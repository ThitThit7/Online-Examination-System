package examModel;

import java.sql.Date;

public class studentResultRow {
    private final int studentId;
    private final int examId;
    private final String examTitle;
    private final int mark;
    private final int fullMark;
    private final Date date;
    private final String subject;

    public studentResultRow(int studentId, int examId, String examTitle,  int mark, int fullMark, Date date, String subject) {
        this.studentId = studentId;
        this.examId = examId;
        this.examTitle = examTitle;
        this.mark = mark;
        this.fullMark = fullMark;
        this.date = date;
        this.subject = subject;
    }

    public int getStudentId() { return studentId; }
    public int getExamId() { return examId; }
    public String getExamTitle() { return examTitle; }
    public int getMark() { return mark; }
    public Date getDate() { return date; }

    public String getSubject() {
        return subject;
    }

    public int getFullMark() {
        return fullMark;
    }

    public double getPercentage(){
        if(fullMark<=0) return 0;
        return (mark * 100.0)/fullMark;
    }
}