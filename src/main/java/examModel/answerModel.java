package examModel;

public class answerModel {

    int id;
    int examId;
    int studentId;
    int questionId;
    String selectedOption;

    public answerModel(int examId, int studentId, int questionId, String selectedOption) {
        this.examId = examId;
        this.studentId = studentId;
        this.questionId = questionId;
        this.selectedOption = selectedOption;
    }

    public answerModel(int id, int examId, int studentId, int questionId, String selectedOption) {
        this.id = id;
        this.examId = examId;
        this.studentId = studentId;
        this.questionId = questionId;
        this.selectedOption = selectedOption;
    }

    public answerModel() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public String getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }
}
