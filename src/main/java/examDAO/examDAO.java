package examDAO;

import com.example.examproject.DBConnection;
import examModel.examModel;
import examModel.examRowModel;
import examModel.examTypeRowModel;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class examDAO {

    private Connection con;

    public examDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int insert(examModel exam) throws SQLException {
        String sql = "INSERT INTO examtype(title, teacher_id, course_id, subject_id, year, date, duration, status, full_mark) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, exam.getTitle());
            ps.setInt(2, exam.getTeacherId());
            ps.setInt(3, exam.getCourseId());
            ps.setInt(4, exam.getSubjectId());
            ps.setInt(5, exam.getYear());
            ps.setDate(6, toSqlDate(exam.getDate()));
            ps.setInt(7, exam.getDuration());
            ps.setString(8, "DRAFT");
            ps.setInt(9, exam.getFullMark());

            int row = ps.executeUpdate();
            if (row != 1) {
                throw new SQLException("Failed to create exam.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to create exam.");
    }

    public void refreshFullMarkByQuestionCount(int examId) throws SQLException {
        String sql = "UPDATE examtype e " +
                "SET e.full_mark = (SELECT COUNT(*) FROM question q WHERE q.exam_id = e.id) " +
                "WHERE e.id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, examId);
            ps.executeUpdate();
        }
    }

    public boolean existsExamById(int examId) {
        String sql = "SELECT id FROM examtype WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<examTypeRowModel> getMyExamRows(int teacherId) throws Exception {
        List<examTypeRowModel> list = new ArrayList<>();

        String sql = """
            SELECT e.id, e.title,
                   c.name AS department,
                   s.name AS subject,
                   e.year, e.date, e.status, e.duration
            FROM examtype e
            JOIN course c ON e.course_id = c.id
            JOIN subject s ON e.subject_id = s.id
            WHERE e.teacher_id = ?
              AND e.status <> 'DELETED'
            ORDER BY
                CASE
                    WHEN e.status = 'DRAFT' THEN 0
                    ELSE 1
                END,
                e.id DESC
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    examTypeRowModel row = new examTypeRowModel(
                            no++,
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("department"),
                            rs.getString("subject"),
                            rs.getInt("year"),
                            rs.getDate("date"),
                            rs.getString("status"),
                            rs.getString("duration")
                    );
                    list.add(row);
                }
            }
        }

        return list;
    }

    public boolean deleteExam(int examId) throws Exception {
        String sql = "UPDATE examtype SET status = 'DELETED' WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<examTypeRowModel> getSubmittedExam(int teacherId) throws SQLException {
        List<examTypeRowModel> list = new ArrayList<>();

        String sql = """
                SELECT e.id, e.title,
                       c.name AS department,
                       s.name AS subject,
                       e.year, e.date, e.status, e.duration
                FROM examtype e
                JOIN course c ON e.course_id = c.id
                JOIN subject s ON e.subject_id = s.id
                WHERE e.teacher_id = ? AND e.status = 'SUBMIT'
                ORDER BY e.date DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    examTypeRowModel row = new examTypeRowModel(
                            no++,
                            rs.getInt("id"),
                            rs.getString("title"),
                            rs.getString("department"),
                            rs.getString("subject"),
                            rs.getInt("year"),
                            rs.getDate("date"),
                            rs.getString("status"),
                            rs.getString("duration")
                    );
                    list.add(row);
                }
            }
        }

        return list;
    }

    //exam list by admin
    public List<examRowModel> getExam() throws SQLException {
        List<examRowModel> list = new ArrayList<>();

        String sql = """
                SELECT e.title,
                       s.name AS subject,
                       t.name AS teacher,
                       e.date,
                       e.year
                FROM examtype e
                INNER JOIN subject s ON s.id = e.subject_id
                LEFT JOIN teacher t ON t.id = e.teacher_id
                WHERE e.status = 'SUBMIT'
                ORDER BY e.date DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int no = 1;
            while (rs.next()) {
                examRowModel row = new examRowModel(
                        no++,
                        rs.getString("title"),
                        rs.getString("subject"),
                        rs.getString("teacher"),
                        rs.getDate("date"),
                        rs.getString("year")
                );
                list.add(row);
            }
        }

        return list;
    }

    public boolean submitExam(int examId) {
        String sql = "UPDATE examtype SET status = 'SUBMIT', submit_time = NOW() WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public int countSubmittedExams(int teacherId) {
        String sql = "SELECT COUNT(*) AS total FROM examtype WHERE teacher_id = ? AND status = 'SUBMIT'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getTotalExam() {
        String sql = "SELECT COUNT(*) FROM examtype WHERE status = 'SUBMIT'";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public List<examRowModel> getCompletedExamsByStudent(int studentId) {
        List<examRowModel> list = new ArrayList<>();

        String sql = """
        SELECT e.id,
               e.title,
               c.name AS department,
               s.name AS subject,
               e.year,
               e.date,
               e.duration
        FROM result r
        JOIN examtype e ON r.exam_id = e.id
        JOIN course c ON e.course_id = c.id
        JOIN subject s ON e.subject_id = s.id
        WHERE r.student_id = ?
        ORDER BY r.Date DESC, e.id DESC
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    examRowModel row = new examRowModel();
                    row.setNo(no++);
                    row.setId(rs.getInt("id"));
                    row.setTitle(rs.getString("title"));
                    row.setDepartment(rs.getString("department"));
                    row.setSubject(rs.getString("subject"));
                    row.setYear(String.valueOf(rs.getInt("year")));
                    row.setDate(rs.getDate("date"));
                    row.setDuration(rs.getInt("duration"));
                    row.setAnswered(true);

                    list.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<examRowModel> getStudentDashboardExams(int studentId, int courseId, int year) {
        List<examRowModel> list = new ArrayList<>();

        String sql = """
                SELECT e.id,
                       e.title,
                       c.name AS department,
                       s.name AS subject,
                       e.year,
                       e.date,
                       e.duration,
                       CASE WHEN r.id IS NOT NULL THEN 1 ELSE 0 END AS answered
                FROM examtype e
                JOIN course c ON e.course_id = c.id
                JOIN subject s ON e.subject_id = s.id
                LEFT JOIN result r ON r.exam_id = e.id AND r.student_id = ?
                WHERE e.course_id = ?
                  AND e.year = ?
                  AND e.status = 'SUBMIT'
                  AND e.date >= CURDATE()
                  AND (
                        e.submit_time IS NULL
                        OR NOW() <= DATE_ADD(e.submit_time, INTERVAL e.duration MINUTE)
                      )
                ORDER BY answered ASC, e.date ASC, e.id DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setInt(3, year);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    examRowModel row = new examRowModel();
                    row.setNo(no++);
                    row.setId(rs.getInt("id"));
                    row.setTitle(rs.getString("title"));
                    row.setDepartment(rs.getString("department"));
                    row.setSubject(rs.getString("subject"));
                    row.setYear(String.valueOf(rs.getInt("year")));
                    row.setDate(rs.getDate("date"));
                    row.setDuration(rs.getInt("duration"));
                    row.setAnswered(rs.getInt("answered") == 1);

                    list.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //student exam available
    public boolean isExamAvailable(int examId) {
        String sql = """
                SELECT COUNT(*) AS total
                FROM examtype WHERE id = ?
                  AND status = 'SUBMIT'
                  AND (
                        submit_time IS NULL
                        OR NOW() <= DATE_ADD(submit_time, INTERVAL duration MINUTE)
                  )
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public long getRemainingSeconds(int examId) {
        String sql = """
        SELECT GREATEST(
                TIMESTAMPDIFF(
                    SECOND,
                    NOW(),
                    DATE_ADD(submit_time, INTERVAL duration MINUTE)
                ),
                0
            ) AS remaining_seconds
            FROM examtype
            WHERE id = ?
              AND status = 'SUBMIT'
              AND submit_time IS NOT NULL
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("remaining_seconds");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public List<examRowModel> getMissedExams(int studentId) {
        List<examRowModel> list = new ArrayList<>();

        String sql = """
SELECT e.id,
       e.title,
       c.name AS department,
       s.name AS subject,
       e.year,
       e.date,
       e.duration
FROM examtype e
JOIN course c ON e.course_id = c.id
JOIN subject s ON e.subject_id = s.id
JOIN student st ON st.id = ?
LEFT JOIN result r ON r.exam_id = e.id AND r.student_id = st.id
WHERE e.status = 'SUBMIT'
  AND r.id IS NULL
  AND e.year = st.year
  AND e.course_id = st.course_id
  AND e.subject_id IN (
        SELECT ss.subject_id
        FROM student_subject ss
        WHERE ss.student_id = st.id
  )
  AND (
        e.date < CURDATE()

        OR

        (
          e.date = CURDATE()
          AND e.submit_time IS NOT NULL
          AND NOW() > DATE_ADD(e.submit_time, INTERVAL e.duration MINUTE)
        )
      )
ORDER BY e.date DESC, e.id DESC
""";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;
                while (rs.next()) {
                    examRowModel row = new examRowModel();
                    row.setNo(no++);
                    row.setId(rs.getInt("id"));
                    row.setTitle(rs.getString("title"));
                    row.setDepartment(rs.getString("department"));
                    row.setSubject(rs.getString("subject"));
                    row.setYear(String.valueOf(rs.getInt("year")));
                    row.setDate(rs.getDate("date"));
                    row.setDuration(rs.getInt("duration"));
                    row.setAnswered(false);

                    list.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public int getExamDurationById(int examId) throws Exception {
        String sql = "SELECT duration FROM examtype WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("duration");
                }
            }
        }

        return 0;
    }

    public boolean updateExam(examModel exam) throws Exception {
        String sql = """
                UPDATE examtype
                SET title = ?, course_id = ?, subject_id = ?, year = ?, date = ?, duration = ?
                WHERE id = ? AND teacher_id = ? """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, exam.getTitle());
            ps.setInt(2, exam.getCourseId());
            ps.setInt(3, exam.getSubjectId());
            ps.setInt(4, exam.getYear());
            ps.setDate(5, exam.getDate());
            ps.setInt(6, exam.getDuration());
            ps.setInt(7, exam.getId());
            ps.setInt(8, exam.getTeacherId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean copyExamWithQuestions(int oldExamId, int teacherId) throws Exception {
        try {
            con.setAutoCommit(false);

            String selectExamSql = """
                    SELECT title, teacher_id, course_id, subject_id, year, date, duration, status, full_mark
                    FROM examtype
                    WHERE id = ?
                    """;

            String insertExamSql = """
                    INSERT INTO examtype (title, teacher_id, course_id, subject_id, year, date, duration, status, full_mark)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

            int newExamId = -1;

            try (PreparedStatement ps1 = con.prepareStatement(selectExamSql);
                 PreparedStatement ps2 = con.prepareStatement(insertExamSql, Statement.RETURN_GENERATED_KEYS)) {

                ps1.setInt(1, oldExamId);

                try (ResultSet rs = ps1.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    String newTitle = rs.getString("title") + " Copy";
                    int courseId = rs.getInt("course_id");
                    int subjectId = rs.getInt("subject_id");
                    int year = rs.getInt("year");
                    Date date = rs.getDate("date");
                    int duration = rs.getInt("duration");
                    int fullMark = rs.getInt("full_mark");

                    ps2.setString(1, newTitle);
                    ps2.setInt(2, teacherId);
                    ps2.setInt(3, courseId);
                    ps2.setInt(4, subjectId);
                    ps2.setInt(5, year);
                    ps2.setDate(6, date);
                    ps2.setInt(7, duration);
                    ps2.setString(8, "DRAFT");
                    ps2.setInt(9, fullMark);

                    int affected = ps2.executeUpdate();
                    if (affected == 0) {
                        con.rollback();
                        return false;
                    }

                    try (ResultSet keys = ps2.getGeneratedKeys()) {
                        if (keys.next()) {
                            newExamId = keys.getInt(1);
                        } else {
                            con.rollback();
                            return false;
                        }
                    }
                }
            }

            String selectQuestionSql = """
        SELECT question, optionA, optionB, optionC, optionD, correct,
               question_image, optionA_image, optionB_image, optionC_image, optionD_image
        FROM question
        WHERE exam_id = ?
        ORDER BY id ASC
        """;

            String insertQuestionSql = """
        INSERT INTO question (
            exam_id, question, optionA, optionB, optionC, optionD, correct,
            question_image, optionA_image, optionB_image, optionC_image, optionD_image
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

            try (PreparedStatement ps3 = con.prepareStatement(selectQuestionSql);
                 PreparedStatement ps4 = con.prepareStatement(insertQuestionSql)) {

                ps3.setInt(1, oldExamId);

                try (ResultSet rsQ = ps3.executeQuery()) {
                    while (rsQ.next()) {
                        ps4.setInt(1, newExamId);
                        ps4.setString(2, rsQ.getString("question"));
                        ps4.setString(3, rsQ.getString("optionA"));
                        ps4.setString(4, rsQ.getString("optionB"));
                        ps4.setString(5, rsQ.getString("optionC"));
                        ps4.setString(6, rsQ.getString("optionD"));
                        ps4.setString(7, rsQ.getString("correct"));

                        ps4.setString(8, rsQ.getString("question_image"));
                        ps4.setString(9, rsQ.getString("optionA_image"));
                        ps4.setString(10, rsQ.getString("optionB_image"));
                        ps4.setString(11, rsQ.getString("optionC_image"));
                        ps4.setString(12, rsQ.getString("optionD_image"));

                        ps4.executeUpdate();
                    }
                }
            }

            con.commit();
            return true;

        } catch (Exception e) {
            try {
                con.rollback();
            } catch (Exception ignored) {
            }
            throw e;

        } finally {
            try {
                con.setAutoCommit(true);
            } catch (Exception ignored) {
            }
        }
    }

    private Date toSqlDate(java.util.Date utilDate) {
        if (utilDate == null) {
            return null;
        }
        return new Date(utilDate.getTime());
    }
}