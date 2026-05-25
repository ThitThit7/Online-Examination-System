package examDAO;

import com.example.examproject.DBConnection;
import examModel.studentAppearRowModel;
import examModel.studentModel;
import examModel.teacherResultRowModel;

import java.sql.*;
import java.util.*;

public class studentDAO {

    private Connection con;

    public studentDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<studentModel> getAllStudents() throws Exception {
        List<studentModel> list = new ArrayList<>();
        String sql = "SELECT * FROM student WHERE status = 'ACTIVE' ORDER BY id ASC";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                studentModel s = new studentModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("course_id"),
                        rs.getString("status"),
                        rs.getDate("date_of_birth"),
                        rs.getDate("register_date"),
                        rs.getString("year")
                );
                list.add(s);
            }
        }

        return list;
    }

    public studentModel getStudentById(int id) throws Exception {
        studentModel s = null;

        String sql = """
                SELECT st.id,
                       st.name,
                       st.email,
                       st.password,
                       st.course_id,
                       st.status,
                       st.date_of_birth,
                       st.register_date,
                       st.year,
                       c.name AS department,
                       GROUP_CONCAT(sub.name SEPARATOR ', ') AS subject
                FROM student st
                LEFT JOIN course c ON st.course_id = c.id
                LEFT JOIN student_subject ss ON ss.student_id = st.id
                LEFT JOIN subject sub ON ss.subject_id = sub.id
                WHERE st.id = ?
                GROUP BY st.id, st.name, st.email, st.password, st.course_id,
                         st.status, st.date_of_birth, st.year, c.name
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s = new studentModel();

                    s.setStudentId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setEmail(rs.getString("email"));
                    s.setPassword(rs.getString("password"));
                    s.setCourseId(rs.getInt("course_id"));
                    s.setStatus(rs.getString("status"));
                    s.setDate_of_birth(rs.getDate("date_of_birth"));
                    s.setRegisterDate(rs.getDate("register_date"));
                    s.setYear(rs.getString("year"));
                    s.setDepartment(rs.getString("department"));
                    s.setSubject(rs.getString("subject"));
                }
            }
        }

        return s;
    }

    public int getTotalStudents() {
        int total = 0;
        String sql = "SELECT COUNT(*) FROM student WHERE status='ACTIVE'";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    public String getSubjectsByStudentId(int studentId) {
        StringBuilder subjects = new StringBuilder();

        String sql = """
                SELECT s.name
                FROM student_subject ss
                JOIN subject s ON s.id = ss.subject_id
                WHERE ss.student_id = ?
                ORDER BY s.id
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (subjects.length() > 0) {
                        subjects.append(", ");
                    }
                    subjects.append(rs.getString("name"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return subjects.toString();
    }

    public List<studentAppearRowModel> getStudentsByTeacherSubjectAndYear(int teacherId, int year) throws Exception {
        List<studentAppearRowModel> list = new ArrayList<>();

        String sql = """
                SELECT DISTINCT st.id, st.name, st.email, st.date_of_birth
                FROM student st
                JOIN student_subject ss ON ss.student_id = st.id
                JOIN teacher t ON t.subject_id = ss.subject_id
                WHERE t.id = ? AND st.year = ? AND st.status = 'ACTIVE' 
                ORDER BY st.id
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ps.setString(2, formatYearText(year));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new studentAppearRowModel(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getDate("date_of_birth")
                    ));
                }
            }
        }

        return list;
    }

    public int getTotalStudentsByTeacherSubject(int teacherId) throws Exception {
        int total = 0;

        String sql = """
                SELECT COUNT(DISTINCT st.id) AS total
                FROM teacher t
                JOIN student_subject ss ON ss.subject_id = t.subject_id
                JOIN student st ON st.id = ss.student_id
                WHERE t.id = ? AND st.status = 'ACTIVE'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt("total");
                }
            }
        }

        return total;
    }

    public Map<String, Integer> getStudentCountByYearForTeacher(int teacherId) throws Exception {
        Map<String, Integer> map = new HashMap<>();

        String sql = """
                SELECT st.year, COUNT(DISTINCT st.id) AS total
                FROM teacher t
                JOIN student_subject ss ON ss.subject_id = t.subject_id
                JOIN student st ON st.id = ss.student_id
                WHERE t.id = ?
                GROUP BY st.year
                ORDER BY st.year
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("year"), rs.getInt("total"));
                }
            }
        }

        return map;
    }

    public boolean deleteStudent(int id) {
        boolean f = false;

        try {
            String sql = "UPDATE student SET status = 'DELETED', delete_date = ? WHERE id = ?";
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setDate(1, new java.sql.Date(System.currentTimeMillis()));
            ps.setInt(2, id);

            int i = ps.executeUpdate();
            if (i == 1) {
                f = true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return f;
    }

    public List<teacherResultRowModel> getMissedStudentsByExamAndTeacher(int examId, int teacherId) {
        List<teacherResultRowModel> list = new ArrayList<>();

        String sql = """
        SELECT 
               st.id AS student_id,
               st.name AS student_name,
               st.email FROM examtype e
        JOIN student_subject ss ON ss.subject_id = e.subject_id
        JOIN student st ON st.id = ss.student_id
        LEFT JOIN result r ON r.exam_id = e.id AND r.student_id = st.id
        WHERE e.id = ?
          AND e.teacher_id = ?
          AND st.course_id = e.course_id
          AND st.year = CONCAT(
                e.year,
                CASE
                    WHEN e.year = 1 THEN 'st year'
                    WHEN e.year = 2 THEN 'nd year'
                    WHEN e.year = 3 THEN 'rd year'
                    ELSE 'th year'
                END
          )
          AND r.id IS NULL
        ORDER BY st.id ASC
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, examId);
            ps.setInt(2, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new teacherResultRowModel(
                            rs.getInt("student_id"),
                            rs.getString("student_name"),
                            rs.getString("email"),
                            0,
                            0,
                            "-",
                            "Fail"
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean updatePassword(int studentId, String newPassword) throws Exception {
        String sql = "UPDATE student SET password = ? WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<studentModel> getDeletedStudents() {

        List<studentModel> list = new ArrayList<>();

        try {
            String sql = """
            SELECT *  FROM student
            WHERE status = 'DELETED'
            ORDER BY delete_date DESC
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                studentModel student = new studentModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getInt("course_id"),
                        rs.getString("status"),
                        rs.getDate("date_of_birth"),
                        rs.getDate("register_date"),
                        rs.getDate("delete_date"),
                        rs.getString("year")
                );
                list.add(student);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void restoreStudent(int id) {
        try {
            PreparedStatement ps = con.prepareStatement(
                    "UPDATE student SET status='ACTIVE' WHERE id=?"
            );
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //int to String
    private String formatYearText(int year) {
        switch (year) {
            case 1:
                return "1st year";
            case 2:
                return "2nd year";
            case 3:
                return "3rd year";
            case 4:
                return "4th year";
            case 5:
                return "5th year";
            default:
                return year + "th year";
        }
    }
}