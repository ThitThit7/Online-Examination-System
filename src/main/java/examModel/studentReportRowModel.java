package examModel;

import java.sql.Date;

public class studentReportRowModel {
    private int no;
    private int examId;
    private String examTitle;
    private String subject;
    private Date date;
    private int mark;
    private int wrong;
    private int fullMark;
    private String percentageText;
    private String grade;
    private String rank;

    public studentReportRowModel(int no,
                                 int examId,
                                 String examTitle,
                                 String subject,
                                 Date date,
                                 int mark,
                                 int wrong,
                                 int fullMark,
                                 String percentageText,
                                 String grade,
                                 String rank) {
        this.no = no;
        this.examId = examId;
        this.examTitle = examTitle;
        this.subject = subject;
        this.date = date;
        this.mark = mark;
        this.wrong = wrong;
        this.fullMark = fullMark;
        this.percentageText = percentageText;
        this.grade = grade;
        this.rank = rank;
    }

    public int getNo() { return no; }
    public int getExamId() { return examId; }
    public String getExamTitle() { return examTitle; }
    public String getSubject() { return subject; }
    public Date getDate() { return date; }
    public int getMark() { return mark; }
    public int getWrong() { return wrong; }
    public int getFullMark() { return fullMark; }
    public String getPercentageText() { return percentageText; }
    public String getGrade() { return grade; }
    public String getRank() { return rank; }


    public void setNo(int no) {
        this.no = no;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public void setExamTitle(String examTitle) {
        this.examTitle = examTitle;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public void setMark(int mark) {
        this.mark = mark;
    }

    public void setWrong(int wrong) {
        this.wrong = wrong;
    }

    public void setFullMark(int fullMark) {
        this.fullMark = fullMark;
    }

    public void setPercentageText(String percentageText) {
        this.percentageText = percentageText;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public double getPercentage() {
        if (fullMark <= 0) return 0;
        return (mark * 100.0) / fullMark;
    }
}