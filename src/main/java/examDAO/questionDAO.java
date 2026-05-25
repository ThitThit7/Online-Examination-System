package examDAO;

import com.example.examproject.DBConnection;
import examModel.questionModel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class questionDAO {

    examDAO examDao = new examDAO();

    private Connection con;

    public questionDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean insert(questionModel q) {
        if (q == null || !examDao.existsExamById(q.getExamId())) {
            return false;
        }

        String sql = "INSERT INTO question(" +
                "exam_id, question, optionA, optionB, optionC, optionD, correct, " +
                "question_image, optionA_image, optionB_image, optionC_image, optionD_image" +
                ") VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, q.getExamId());
            ps.setString(2, q.getQuestion());
            ps.setString(3, q.getOptionA());
            ps.setString(4, q.getOptionB());
            ps.setString(5, q.getOptionC());
            ps.setString(6, q.getOptionD());
            ps.setString(7, q.getCorrect());

            ps.setString(8, q.getQuestionImage());
            ps.setString(9, q.getOptionAImage());
            ps.setString(10, q.getOptionBImage());
            ps.setString(11, q.getOptionCImage());
            ps.setString(12, q.getOptionDImage());

            boolean ok = ps.executeUpdate() > 0;

            if (ok) {
                examDao.refreshFullMarkByQuestionCount(q.getExamId());
            }

            return ok;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public String getExamTitleById(int examId) throws Exception {
        String sql = "SELECT title FROM examtype WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("title");
                }
            }
        }

        return "-";
    }

    public String getExamSubjectById(int examId) throws Exception {
        String sql = """
                SELECT s.name
                FROM examtype e
                JOIN subject s ON e.subject_id = s.id
                WHERE e.id = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        }

        return "-";
    }

    public List<questionModel> getByExamId(int examId) throws Exception {
        List<questionModel> list = new ArrayList<>();

        String sql = "SELECT * FROM question WHERE exam_id = ? ORDER BY id ASC";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    questionModel q = new questionModel(
                            rs.getInt("id"),
                            rs.getInt("exam_id"),
                            rs.getString("question"),
                            rs.getString("optionA"),
                            rs.getString("optionB"),
                            rs.getString("optionC"),
                            rs.getString("optionD"),
                            rs.getString("correct"),
                            rs.getString("question_image"),
                            rs.getString("optionA_image"),
                            rs.getString("optionB_image"),
                            rs.getString("optionC_image"),
                            rs.getString("optionD_image")
                    );
                    list.add(q);
                }
            }
        }

        return list;
    }


    public boolean updateInline(
            int id,
            String question,
            String questionImage,
            String optionA,
            String optionAImage,
            String optionB,
            String optionBImage,
            String optionC,
            String optionCImage,
            String optionD,
            String optionDImage,
            String correct
    ) throws Exception {

        String sql = "UPDATE question " +
                "SET question = ?, question_image = ?, " +
                "optionA = ?, optionA_image = ?, " +
                "optionB = ?, optionB_image = ?, " +
                "optionC = ?, optionC_image = ?, " +
                "optionD = ?, optionD_image = ?, " +
                "correct = ? " +
                "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, question);
            ps.setString(2, questionImage);

            ps.setString(3, optionA);
            ps.setString(4, optionAImage);

            ps.setString(5, optionB);
            ps.setString(6, optionBImage);

            ps.setString(7, optionC);
            ps.setString(8, optionCImage);

            ps.setString(9, optionD);
            ps.setString(10, optionDImage);

            ps.setString(11, correct);
            ps.setInt(12, id);

            return ps.executeUpdate() > 0;
        }
    }


    public boolean delete(int id) throws Exception {
        Integer examId = null;

        String selectSql = "SELECT exam_id FROM question WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(selectSql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    examId = rs.getInt("exam_id");
                } else {
                    return false;
                }
            }
        }

        String deleteSql = "DELETE FROM question WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(deleteSql)) {

            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;

            if (ok && examId != null) {
                examDao.refreshFullMarkByQuestionCount(examId);
            }

            return ok;
        }
    }


    public List<questionModel> getQuestionByExamIdAndTeacher(int examId, int teacherId) throws Exception {
        List<questionModel> list = new ArrayList<>();

        String sql = """
                SELECT q.id,
                       q.exam_id,
                       q.question,
                       q.question_image,
                       q.optionA,
                       q.optionA_image,
                       q.optionB,
                       q.optionB_image,
                       q.optionC,
                       q.optionC_image,
                       q.optionD,
                       q.optionD_image,
                       q.correct
                FROM question q
                JOIN examtype e ON q.exam_id = e.id
                WHERE q.exam_id = ?
                  AND e.teacher_id = ?
                ORDER BY q.id ASC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);
            ps.setInt(2, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;

                while (rs.next()) {
                    questionModel q = new questionModel();

                    q.setNo(no++);
                    q.setId(rs.getInt("id"));
                    q.setExamId(rs.getInt("exam_id"));

                    q.setQuestion(rs.getString("question"));
                    q.setQuestionImage(rs.getString("question_image"));

                    q.setOptionA(rs.getString("optionA"));
                    q.setOptionAImage(rs.getString("optionA_image"));

                    q.setOptionB(rs.getString("optionB"));
                    q.setOptionBImage(rs.getString("optionB_image"));

                    q.setOptionC(rs.getString("optionC"));
                    q.setOptionCImage(rs.getString("optionC_image"));

                    q.setOptionD(rs.getString("optionD"));
                    q.setOptionDImage(rs.getString("optionD_image"));

                    q.setCorrect(rs.getString("correct"));

                    list.add(q);
                }
            }
        }

        return list;
    }

}