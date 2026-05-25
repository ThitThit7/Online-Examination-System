package examDAO;

import com.example.examproject.DBConnection;
import examModel.answerModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

public class answerDAO {

    private Connection con;

    public answerDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean insertAnswer(int examId, int studentId, List<answerModel> answers) {
        String deleteSql = "DELETE FROM answer WHERE exam_id = ? AND student_id = ?";
        String insertSql = "INSERT INTO answer (exam_id, student_id, question_id, selected_option) VALUES (?, ?, ?, ?)";

        try {
            con.setAutoCommit(false);

            if (!existsExam(con, examId)) {
                throw new Exception("Exam id not found: " + examId);
            }

            if (!existsStudent(con, studentId)) {
                throw new Exception("Student id not found: " + studentId);
            }

            try (PreparedStatement psDelete = con.prepareStatement(deleteSql)) {
                psDelete.setInt(1, examId);
                psDelete.setInt(2, studentId);
                psDelete.executeUpdate();
            }

            try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                if (answers != null) {
                    for (answerModel a : answers) {
                        if (a == null) {
                            continue;
                        }

                        int answerExamId = a.getExamId();
                        int answerStudentId = a.getStudentId();
                        int questionId = a.getQuestionId();
                        String selectedOption = a.getSelectedOption() == null ? "" : a.getSelectedOption().trim();

                        if (answerExamId != examId) {
                            throw new Exception("Exam id mismatch in answers list.");
                        }

                        if (answerStudentId != studentId) {
                            throw new Exception("Student id mismatch in answers list.");
                        }

                        if (!existsQuestionForExam(con, questionId, examId)) {
                            throw new Exception("Question id " + questionId + " does not belong to exam id " + examId);
                        }

                        psInsert.setInt(1, answerExamId);
                        psInsert.setInt(2, answerStudentId);
                        psInsert.setInt(3, questionId);
                        psInsert.setString(4, selectedOption);
                        psInsert.addBatch();
                    }
                }

                psInsert.executeBatch();
            }

            con.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();

            try {
                con.rollback();
            } catch (Exception rollbackEx) {
                rollbackEx.printStackTrace();
            }

            return false;

        } finally {
            try {
                con.setAutoCommit(true);
            } catch (Exception closeEx) {
                closeEx.printStackTrace();
            }
        }
    }

    private boolean existsExam(Connection con, int examId) throws Exception {
        String sql = "SELECT id FROM examtype WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existsStudent(Connection con, int studentId) throws Exception {
        String sql = "SELECT id FROM student WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existsQuestionForExam(Connection con, int questionId, int examId) throws Exception {
        String sql = "SELECT id FROM question WHERE id = ? AND exam_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.setInt(2, examId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}