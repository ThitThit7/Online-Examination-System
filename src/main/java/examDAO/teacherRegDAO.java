package examDAO;

import com.example.examproject.DBConnection;
import examModel.teacherModel;
import examModel.teacherRegModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class teacherRegDAO {

    private Connection con;

    public teacherRegDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean insertTeacher(teacherRegModel t) {
        boolean ok = false;

        String sql = """
                INSERT INTO teacher_registration
                (name, email, password, course_id, status, subject_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getEmail());
            ps.setString(3, t.getPassword());
            ps.setInt(4, t.getCourseId());
            ps.setString(5, "PENDING");
            ps.setInt(6, t.getSubjectId());

            ok = ps.executeUpdate() == 1;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    public boolean rejectTeacher(String name) {
        boolean ok = false;

        String sql = "DELETE FROM teacher_registration WHERE name = ? AND status = 'PENDING'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ok = ps.executeUpdate() == 1;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    public List<teacherRegModel> getAllPendingTeachers() {
        List<teacherRegModel> list = new ArrayList<>();

        String sql = """
                SELECT *
                FROM teacher_registration
                WHERE status = 'PENDING'
                ORDER BY id DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                teacherRegModel t = new teacherRegModel();
                t.setId(rs.getInt("id"));
                t.setName(rs.getString("name"));
                t.setEmail(rs.getString("email"));
                t.setPassword(rs.getString("password"));
                t.setCourseId(rs.getInt("course_id"));
                t.setStatus(rs.getString("status"));
                t.setSubjectId(rs.getInt("subject_id"));
                t.setRegisterDate(rs.getDate("register_date"));
                list.add(t);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean approveTeacher(String name) {
        boolean ok = false;

        String insertSql = """
                INSERT INTO teacher
                (name, email, password, course_id, status, subject_id)
                SELECT name, email, password, course_id, 'ACTIVE', subject_id
                FROM teacher_registration
                WHERE name = ? AND status = 'PENDING'
                """;

        String deleteSql = """
                DELETE FROM teacher_registration
                WHERE name = ? AND status = 'PENDING'
                """;

        try {
            con.setAutoCommit(false);

            try (PreparedStatement psInsert = con.prepareStatement(insertSql);
                 PreparedStatement psDelete = con.prepareStatement(deleteSql)) {

                psInsert.setString(1, name);
                int inserted = psInsert.executeUpdate();

                psDelete.setString(1, name);
                int deleted = psDelete.executeUpdate();

                if (inserted == 1 && deleted == 1) {
                    con.commit();
                    ok = true;
                } else {
                    con.rollback();
                }

            } catch (Exception e) {
                con.rollback();
                e.printStackTrace();
            } finally {
                con.setAutoCommit(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    public int getTotalPendingTeachers() {
        int total = 0;

        String sql = """
                SELECT COUNT(*)
                FROM teacher_registration
                WHERE status IN ('PENDING', 'UPDATE')
                """;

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

    public boolean requestProfileUpdate(teacherModel t) {
        boolean ok = false;

        String checkSql = """
                SELECT id
                FROM teacher_registration
                WHERE teacher_id = ? AND status = 'UPDATE'
                """;

        String insertSql = """
                INSERT INTO teacher_registration
                (teacher_id, name, email, password, course_id, subject_id, status)
                VALUES (?, ?, ?, ?, ?, ?, 'UPDATE')
                """;

        String updateSql = """
                UPDATE teacher_registration
                SET name = ?, email = ?, password = ?, course_id = ?, subject_id = ?
                WHERE teacher_id = ? AND status = 'UPDATE'
                """;

        try (PreparedStatement psCheck = con.prepareStatement(checkSql)) {
            psCheck.setInt(1, t.getTeacherId());

            try (ResultSet rs = psCheck.executeQuery()) {
                if (rs.next()) {
                    try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
                        psUpdate.setString(1, t.getName());
                        psUpdate.setString(2, t.getEmail());
                        psUpdate.setString(3, t.getPassword());
                        psUpdate.setInt(4, t.getCourseId());
                        psUpdate.setInt(5, t.getSubjectId());
                        psUpdate.setInt(6, t.getTeacherId());

                        ok = psUpdate.executeUpdate() == 1;
                    }
                } else {
                    try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                        psInsert.setInt(1, t.getTeacherId());
                        psInsert.setString(2, t.getName());
                        psInsert.setString(3, t.getEmail());
                        psInsert.setString(4, t.getPassword());
                        psInsert.setInt(5, t.getCourseId());
                        psInsert.setInt(6, t.getSubjectId());

                        ok = psInsert.executeUpdate() == 1;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    public List<teacherRegModel> getAllPendingTeacherUpdateRequests() {
        List<teacherRegModel> list = new ArrayList<>();

        String sql = """
                SELECT tr.id,
                       tr.teacher_id,
                       tr.name,
                       tr.email,
                       tr.password,
                       tr.course_id,
                       tr.subject_id,
                       tr.status,
                       t.register_date
                FROM teacher_registration tr
                JOIN teacher t ON tr.teacher_id = t.id
                WHERE tr.status = 'UPDATE'
                ORDER BY tr.id DESC
                """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                teacherRegModel t = new teacherRegModel();
                t.setId(rs.getInt("id"));
                t.setTeacherId(rs.getInt("teacher_id"));
                t.setName(rs.getString("name"));
                t.setEmail(rs.getString("email"));
                t.setPassword(rs.getString("password"));
                t.setCourseId(rs.getInt("course_id"));
                t.setSubjectId(rs.getInt("subject_id"));
                t.setStatus(rs.getString("status"));
                t.setRegisterDate(rs.getDate("register_date"));
                list.add(t);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean approveTeacherProfileUpdate(String name) {
        boolean ok = false;

        String selectSql = """
                SELECT id, teacher_id, name, email, password, course_id, subject_id
                FROM teacher_registration
                WHERE name = ? AND status = 'UPDATE'
                ORDER BY id DESC
                LIMIT 1
                """;

        String updateTeacherSql = """
                UPDATE teacher
                SET name = ?, email = ?, password = ?, course_id = ?, subject_id = ?
                WHERE id = ?
                """;

        String deleteRegSql = """
                DELETE FROM teacher_registration
                WHERE id = ?
                """;

        try {
            con.setAutoCommit(false);

            try (PreparedStatement psSelect = con.prepareStatement(selectSql);
                 PreparedStatement psUpdate = con.prepareStatement(updateTeacherSql);
                 PreparedStatement psDelete = con.prepareStatement(deleteRegSql)) {

                psSelect.setString(1, name);

                int regId;
                int teacherId;
                String teacherName;
                String email;
                String password;
                int courseId;
                int subjectId;

                try (ResultSet rs = psSelect.executeQuery()) {
                    if (!rs.next()) {
                        con.rollback();
                        return false;
                    }

                    regId = rs.getInt("id");
                    teacherId = rs.getInt("teacher_id");
                    teacherName = rs.getString("name");
                    email = rs.getString("email");
                    password = rs.getString("password");
                    courseId = rs.getInt("course_id");
                    subjectId = rs.getInt("subject_id");
                }

                psUpdate.setString(1, teacherName);
                psUpdate.setString(2, email);
                psUpdate.setString(3, password);
                psUpdate.setInt(4, courseId);
                psUpdate.setInt(5, subjectId);
                psUpdate.setInt(6, teacherId);

                int updated = psUpdate.executeUpdate();

                psDelete.setInt(1, regId);
                int deleted = psDelete.executeUpdate();

                if (updated == 1 && deleted == 1) {
                    con.commit();
                    ok = true;
                } else {
                    con.rollback();
                }

            } catch (Exception e) {
                con.rollback();
                e.printStackTrace();
            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    public boolean rejectTeacherProfileUpdate(String name) {
        boolean ok = false;

        String sql = """
                DELETE FROM teacher_registration
                WHERE name = ? AND status = 'UPDATE'
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ok = ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }
}