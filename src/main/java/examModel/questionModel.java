package examModel;

import javafx.scene.control.Label;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;

public class questionModel {

    private int no;
    private int id;
    private int examId;

    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private String correct;

    private String questionImage;
    private String optionAImage;
    private String optionBImage;
    private String optionCImage;
    private String optionDImage;

    public ToggleGroup group = new ToggleGroup();
    public Label feedbackLabel = new Label();
    public Label correctLabel = new Label();
    public VBox feedbackBox = new VBox();

    public questionModel() {
    }

    public questionModel(int qid, String qtext) {
        this.id = qid;
        this.question = qtext;
    }

    public questionModel(int id,
                         int examId,
                         String question,
                         String optionA,
                         String optionB,
                         String optionC,
                         String optionD,
                         String correct,
                         String questionImage,
                         String optionAImage,
                         String optionBImage,
                         String optionCImage,
                         String optionDImage) {
        this.id = id;
        this.examId = examId;
        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correct = correct;
        this.questionImage = questionImage;
        this.optionAImage = optionAImage;
        this.optionBImage = optionBImage;
        this.optionCImage = optionCImage;
        this.optionDImage = optionDImage;
    }

    public questionModel(int no,
                         int id,
                         int examId,
                         String question,
                         String optionA,
                         String optionB,
                         String optionC,
                         String optionD,
                         String correct) {
        this.no = no;
        this.id = id;
        this.examId = examId;
        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correct = correct;
    }

    public questionModel(int no,
                         int id,
                         int examId,
                         String question,
                         String optionA,
                         String optionB,
                         String optionC,
                         String optionD,
                         String correct,
                         String questionImage,
                         String optionAImage,
                         String optionBImage,
                         String optionCImage,
                         String optionDImage) {
        this.no = no;
        this.id = id;
        this.examId = examId;
        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correct = correct;
        this.questionImage = questionImage;
        this.optionAImage = optionAImage;
        this.optionBImage = optionBImage;
        this.optionCImage = optionCImage;
        this.optionDImage = optionDImage;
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

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public String getCorrect() {
        return correct;
    }

    public void setCorrect(String correct) {
        this.correct = correct;
    }

    public String getQuestionImage() {
        return questionImage;
    }

    public void setQuestionImage(String questionImage) {
        this.questionImage = questionImage;
    }

    public String getOptionAImage() {
        return optionAImage;
    }

    public void setOptionAImage(String optionAImage) {
        this.optionAImage = optionAImage;
    }

    public String getOptionBImage() {
        return optionBImage;
    }

    public void setOptionBImage(String optionBImage) {
        this.optionBImage = optionBImage;
    }

    public String getOptionCImage() {
        return optionCImage;
    }

    public void setOptionCImage(String optionCImage) {
        this.optionCImage = optionCImage;
    }

    public String getOptionDImage() {
        return optionDImage;
    }

    public void setOptionDImage(String optionDImage) {
        this.optionDImage = optionDImage;
    }
}