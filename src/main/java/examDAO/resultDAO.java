package examDAO;

import com.example.examproject.DBConnection;
import examModel.studentReportRowModel;
import examModel.studentResultRow;
import examModel.teacherPassRateRowModel;
import examModel.teacherResultRowModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class resultDAO {

    private Connection con;

    public resultDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean insertResult(int examId, int studentId, int mark) {
        if (!existsExam(examId) || !existsStudent(studentId)) {
            return false;
        }

        String sql = """
                INSERT INTO result (exam_id, student_id, mark, Date)
                VALUES (?, ?, ?, NOW())
                ON DUPLICATE KEY UPDATE
                    mark = VALUES(mark),
                    Date = NOW()
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);
            ps.setInt(2, studentId);
            ps.setInt(3, mark);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //student result page
    public List<studentResultRow> getResultsByStudent(int studentId) {
        List<studentResultRow> list = new ArrayList<>();

        String sql = """
                SELECT
                    r.exam_id,
                    e.title AS exam_title,
                    s.name AS subject_name,
                    r.mark,
                    r.Date,
                    e.full_mark
                FROM result r
                JOIN examtype e ON e.id = r.exam_id
                JOIN subject s ON s.id = e.subject_id
                WHERE r.student_id = ?
                ORDER BY r.Date DESC, r.id DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;

                while (rs.next()) {
                    int examId = rs.getInt("exam_id");
                    String examTitle = rs.getString("exam_title");
                    String subjectName = rs.getString("subject_name");
                    int mark = rs.getInt("mark");
                    int fullMark = rs.getInt("full_mark");

                    Timestamp ts = rs.getTimestamp("Date");
                    Date dateValue = (ts == null) ? null : new Date(ts.getTime());

                    studentResultRow row = new studentResultRow(
                            no++,
                            examId,
                            examTitle,
                            mark,
                            fullMark,
                            dateValue,
                            subjectName
                    );

                    list.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<teacherResultRowModel> getResultsByExamAndTeacher(int examId, int teacherId) {
        List<teacherResultRowModel> list = new ArrayList<>();

        String sql = """
                SELECT
                    s.id AS student_id,
                    s.name AS student_name,
                    s.email,
                    r.mark,
                    e.full_mark
                FROM result r
                JOIN student s ON s.id = r.student_id
                JOIN examtype e ON e.id = r.exam_id
                WHERE r.exam_id = ?
                  AND e.teacher_id = ?
                ORDER BY r.mark DESC, s.name ASC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);
            ps.setInt(2, teacherId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int studentId = rs.getInt("student_id");
                    String studentName = rs.getString("student_name");
                    String email = rs.getString("email");
                    int mark = rs.getInt("mark");
                    int fullMark = rs.getInt("full_mark");

                    int wrong = Math.max(0, fullMark - mark);
                    double percent = fullMark > 0 ? (mark * 100.0 / fullMark) : 0;

                    String grade = calculateGrade(mark, fullMark);

                    list.add(new teacherResultRowModel(
                            studentId,
                            studentName,
                            email,
                            mark,
                            wrong,
                            String.format("%.1f%%", percent),
                            grade
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public double getPassRateByTeacher(int teacherId) {
        double passRate = 0;

        String sql = """
                SELECT
                    COUNT(
                        CASE
                            WHEN r.mark >= (e.full_mark * 2.0/5.0) THEN 1
                        END
                    ) * 100.0 / COUNT(*) AS pass_rate
                FROM result r
                JOIN examtype e ON r.exam_id = e.id
                WHERE e.teacher_id = ?
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    passRate = rs.getDouble("pass_rate");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return passRate;
    }


    public List<teacherPassRateRowModel> getPassRateByExamForTeacher(int teacherId) {
        List<teacherPassRateRowModel> list = new ArrayList<>();

        String sql = """
                SELECT
                    e.id AS exam_id,
                    e.title,
                    c.name AS department,
                    s.name AS subject,
                    e.year,
                    COUNT(r.id) AS total_students,
                    COUNT(
                        CASE
                            WHEN r.mark >= (e.full_mark * 2.0/5.0) THEN 1
                        END
                    ) * 100.0 / NULLIF(COUNT(r.id), 0) AS pass_rate
                FROM examtype e
                JOIN course c ON e.course_id = c.id
                JOIN subject s ON e.subject_id = s.id
                LEFT JOIN result r ON r.exam_id = e.id
                WHERE e.teacher_id = ? AND e.status = 'SUBMIT'
                GROUP BY e.id, e.title, c.name, s.name, e.year
                ORDER BY e.date DESC, e.id DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    teacherPassRateRowModel row = new teacherPassRateRowModel(
                            rs.getInt("exam_id"),
                            rs.getString("title"),
                            rs.getString("department"),
                            rs.getString("subject"),
                            rs.getInt("year"),
                            rs.getInt("total_students"),
                            rs.getDouble("pass_rate")
                    );
                    list.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<teacherPassRateRowModel> getPassRateChartByExamForTeacher(int teacherId) {
        List<teacherPassRateRowModel> list = new ArrayList<>();

        String sql = """
                SELECT
                    e.id AS exam_id,
                    e.title,
                    c.name AS department,
                    s.name AS subject,
                    e.year,COUNT(r.id) AS total_students,
                    COUNT(
                       CASE
                            WHEN r.mark >= (e.full_mark * 2.0/5.0) THEN 1
                        END
                    ) * 100.0 / NULLIF(COUNT(r.id), 0) AS pass_rate
                FROM examtype e
                JOIN course c ON e.course_id = c.id
                JOIN subject s ON e.subject_id = s.id
                LEFT JOIN result r ON r.exam_id = e.id
                WHERE e.teacher_id = ? AND e.status = 'SUBMIT'
                GROUP BY e.id, e.title, c.name, s.name, e.year
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    teacherPassRateRowModel row = new teacherPassRateRowModel(
                            rs.getInt("exam_id"),
                            rs.getString("title"),
                            rs.getString("department"),
                            rs.getString("subject"),
                            rs.getInt("year"),
                            rs.getInt("total_students"),
                            rs.getDouble("pass_rate")
                    );
                    list.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //departments from admin result
    public List<String> getAllDepartments() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT name FROM course ORDER BY name";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    //year by admin result
    public List<String> getAllYears() {
        List<String> list = new ArrayList<>();
        list.add("1st Year");
        list.add("2nd Year");
        list.add("3rd Year");
        list.add("4th Year");
        list.add("5th Year");
        return list;
    }

    public List<String> getSubjectsByDepartment(String department) {
        List<String> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT DISTINCT sub.name
                FROM examtype e
                JOIN course c ON e.course_id = c.id
                JOIN subject sub ON e.subject_id = sub.id
                WHERE e.status = 'SUBMIT'
                """);

        List<Object> params = new ArrayList<>();

        //by department name
        if (department != null && !department.equals("All Departments")) {
            sql.append(" AND c.name = ?");
            params.add(department);
        }

        sql.append(" ORDER BY sub.name");

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("name"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }


    //exam by department,year,subject for admin result
    public List<String> getExamsByFilters(String department, String year, String subject) {
        List<String> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT DISTINCT e.title
                FROM examtype e
                JOIN course c ON e.course_id = c.id
                JOIN subject sub ON e.subject_id = sub.id
                WHERE e.status = 'SUBMIT'
                """);

        List<Object> params = new ArrayList<>();

        if (department != null && !department.equals("All Departments")) {
            sql.append(" AND c.name = ?");
            params.add(department);
        }

        //by year
        if (year != null && !year.equals("All Years")) {
            int y = convertYearToInt(year);
            if (y > 0) {
                sql.append(" AND e.year = ?");
                params.add(y);
            }
        }

        //by subject
        if (subject != null && !subject.equals("All Subjects")) {
            sql.append(" AND sub.name = ?");
            params.add(subject);
        }

        sql.append(" ORDER BY e.title");

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("title"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public List<teacherResultRowModel> getFilteredAdminResults(String department,String year, String subject, String exam, String keyword) {

        List<teacherResultRowModel> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT
                    s.id AS student_id,
                    s.name AS student_name,
                    s.email,
                    c.name AS department,
                    e.year,
                    sub.name AS subject_name,
                    e.title AS exam_title,
                    e.full_mark,
                    r.mark
                FROM result r
                JOIN student s ON r.student_id = s.id
                JOIN examtype e ON r.exam_id = e.id
                JOIN course c ON e.course_id = c.id
                JOIN subject sub ON e.subject_id = sub.id
                WHERE e.status = 'SUBMIT'
                """);

        List<Object> params = new ArrayList<>();

        if (department != null && !department.equals("All Departments")) {
            sql.append(" AND c.name = ?");
            params.add(department);
        }

        if (subject != null && !subject.equals("All Subjects")) {
            sql.append(" AND sub.name = ?");
            params.add(subject);
        }

        if (year != null && !year.equals("All Years")) {
            int y = convertYearToInt(year);
            if (y > 0) {
                sql.append(" AND e.year = ?");
                params.add(y);
            }
        }

        if (exam != null && !exam.equals("All Exams")) {
            sql.append(" AND e.title = ?");
            params.add(exam);
        }

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (LOWER(s.name) LIKE ? OR LOWER(s.email) LIKE ?)");
            String k = "%" + keyword.toLowerCase() + "%";
            params.add(k);
            params.add(k);
        }

        sql.append(" ORDER BY e.title, r.mark DESC, s.name ASC");

        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int studentId = rs.getInt("student_id");
                    int mark = rs.getInt("mark");
                    int fullMark = rs.getInt("full_mark");

                    int safeFullMark = fullMark > 0 ? fullMark : 1;
                    int wrong = Math.max(0, safeFullMark - mark);
                    double percentValue = (mark * 100.0) / safeFullMark;
                    String percentage = String.format("%.1f%%", percentValue);

                    String grade = calculateGrade(mark, fullMark);

                    teacherResultRowModel row = new teacherResultRowModel(
                            studentId,
                            rs.getString("student_name"),
                            rs.getString("email"),
                            rs.getString("department"),
                            rs.getInt("year"),
                            rs.getString("subject_name"),
                            rs.getString("exam_title"),
                            mark,
                            wrong,
                            percentage,
                            grade
                    );

                    list.add(row);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    private boolean existsExam(int examId) {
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

    private boolean existsStudent(int studentId) {
        String sql = "SELECT id FROM student WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private String calculateGrade(int mark, int fullMark) {
        if (fullMark <= 0) {
            return "Invalid";
        }

        if (mark < 0 || mark > fullMark) {
            return "Invalid";
        }

        double excellentLine = fullMark * 4.0 / 5.0;
        double goodLine = fullMark * 3.5 / 5.0;
        double passLine = fullMark * 2.0 / 5.0;

        if (mark >= excellentLine) {
            return "Excellent";
        } else if (mark >= goodLine) {
            return "Good";
        } else if (mark >= passLine) {
            return "Pass";
        } else {
            return "Fail";
        }
    }

    public List<studentReportRowModel> getStudentReportRows(int studentId) throws SQLException {
        List<studentReportRowModel> list = new ArrayList<>();

        String sql = """
        SELECT
            x.exam_id,
            x.exam_title,
            x.subject_name,
            x.mark,
            x.full_mark,
            x.exam_date,
            x.rank_no
        FROM (
            SELECT
                r.student_id,
                r.exam_id,
                e.title AS exam_title,
                s.name AS subject_name,
                r.mark,
                e.full_mark,
                r.Date AS exam_date,
                r.report_generated,
                DENSE_RANK() OVER (
                    PARTITION BY e.id, e.year, e.subject_id
                    ORDER BY r.mark DESC
                ) AS rank_no
            FROM result r
            JOIN examtype e ON e.id = r.exam_id
            JOIN subject s ON s.id = e.subject_id
        ) x
        WHERE x.student_id = ? AND x.report_generated = 0
        ORDER BY x.exam_date
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                int no = 1;

                while (rs.next()) {
                    int mark = rs.getInt("mark");
                    int fullMark = rs.getInt("full_mark");
                    int wrong = Math.max(0, fullMark - mark);

                    double percent = (mark * 100.0) / fullMark;

                    String grade;
                    if (percent >= 80) grade = "Excellent";
                    else if (percent >= 70) grade = "Good";
                    else if (percent >= 50) grade = "Pass";
                    else grade = "Fail";

                    String percentText = String.format("%.1f%%", percent);

                    String rank = getRankByExam(studentId, rs.getInt("exam_id"));

                    studentReportRowModel row = new studentReportRowModel(
                            no++,
                            rs.getInt("exam_id"),
                            rs.getString("exam_title"),
                            rs.getString("subject_name"),
                            rs.getDate("exam_date"),
                            mark,
                            wrong,
                            fullMark,
                            percentText,
                            grade,
                            rank
                    );

                    list.add(row);
                }
            }
        }

        return list;
    }

    public void markResultsAsReported(int studentId, List<studentReportRowModel> rows) throws SQLException {
        if (rows == null || rows.isEmpty()) return;

        String sql = """
        UPDATE result
        SET report_generated = 1
        WHERE student_id = ?
          AND exam_id = ?
          AND report_generated = 0
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (studentReportRowModel row : rows) {
                ps.setInt(1, studentId);
                ps.setInt(2, row.getExamId());
                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    public void resetReportedResults(int studentId) throws SQLException {
        String sql = """
        UPDATE result
        SET report_generated = 0
        WHERE student_id = ?
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.executeUpdate();
        }
    }

    public String getOverallRank(int studentId) throws SQLException {
        String sql = """
        SELECT t.student_id,
               DENSE_RANK() OVER (ORDER BY t.avg_percent DESC) AS rank_no,
               COUNT(*) OVER() AS total_students
        FROM (
            SELECT
                r.student_id,
                AVG((r.mark * 100.0) / e.full_mark) AS avg_percent
            FROM result r
            JOIN examtype e ON e.id = r.exam_id
            JOIN student st ON st.id = r.student_id
            WHERE st.status = 'ACTIVE'
            GROUP BY r.student_id
        ) t
        """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                if (rs.getInt("student_id") == studentId) {
                    return rs.getInt("rank_no") + " / " + rs.getInt("total_students");
                }
            }
        }

        return "-";
    }

    public String getRankByExam(int studentId, int examId) throws SQLException {
        String sql = """
    SELECT student_id, rank_no, total_students
    FROM (
        SELECT
            r.student_id,
            DENSE_RANK() OVER (ORDER BY r.mark DESC) AS rank_no,
            COUNT(*) OVER() AS total_students
        FROM result r
        JOIN student st ON st.id = r.student_id
        WHERE r.exam_id = ?
          AND st.status = 'ACTIVE'
    ) t
    WHERE student_id = ?
    """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, examId);
            ps.setInt(2, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("rank_no") + " / " + rs.getInt("total_students");
                }
            }
        }

        return "-";
    }

    public boolean recalculateExamResult(int examId) {

        String sql = """
        UPDATE result r
        JOIN (
            SELECT
                a.exam_id,
                a.student_id,
                SUM(
                    CASE
                        WHEN a.selected_option = q.correct THEN 1
                        ELSE 0
                    END
                ) AS new_mark
            FROM answer a
            JOIN question q ON a.question_id = q.id
            WHERE a.exam_id = ?
            GROUP BY a.exam_id, a.student_id
        ) x
        ON r.exam_id = x.exam_id
        AND r.student_id = x.student_id
        SET r.mark = x.new_mark,
            r.Date = NOW()
    """;

        try(PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            return ps.executeUpdate() > 0;

        } catch(Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //string to int
    private int convertYearToInt(String year) {
        if (year == null) return 0;
        if (year.startsWith("1")) return 1;
        if (year.startsWith("2")) return 2;
        if (year.startsWith("3")) return 3;
        if (year.startsWith("4")) return 4;
        return 0;
    }
}