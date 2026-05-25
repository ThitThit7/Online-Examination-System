package examDAO;

import com.example.examproject.DBConnection;
import examModel.teacherModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class teacherDAO {

    private Connection con;

    public teacherDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<teacherModel> getAllTeachers() throws SQLException {
        List<teacherModel> list = new ArrayList<>();

        String sql = "SELECT * FROM teacher WHERE status = 'ACTIVE' ORDER BY id ASC";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                teacherModel t = new teacherModel(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("status"),
                        rs.getInt("course_id"),
                        rs.getInt("subject_id"),
                        rs.getDate("register_date"),
                        rs.getDate("delete_date")
                );

                list.add(t);
            }
        }

        return list;
    }

    public boolean deleteTeacher(int id) {
        boolean ok = false;

        String sql = "UPDATE teacher SET status = 'DELETED', delete_date = ? WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, new Date(System.currentTimeMillis()));
            ps.setInt(2, id);

            ok = ps.executeUpdate() == 1;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    //count teachers
    public int getTotalTeachers() {
        int total = 0;

        String sql = "SELECT COUNT(*) FROM teacher WHERE status='ACTIVE'";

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

    public teacherModel getTeacherById(int id) throws Exception {
        teacherModel t = null;

        String sql = """
            SELECT tr.id,
                   tr.name,
                   tr.email,
                   tr.password,
                   tr.course_id,
                   tr.subject_id,
                   tr.status,
                   tr.register_date,
                   c.name AS department,
                   s.name AS subject
            FROM teacher tr
            LEFT JOIN course c ON tr.course_id = c.id
            LEFT JOIN subject s ON tr.subject_id = s.id
            WHERE tr.id = ?
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t = new teacherModel();
                    t.setTeacherId(rs.getInt("id"));
                    t.setName(rs.getString("name"));
                    t.setEmail(rs.getString("email"));
                    t.setPassword(rs.getString("password"));
                    t.setCourseId(rs.getInt("course_id"));
                    t.setSubjectId(rs.getInt("subject_id"));
                    t.setStatus(rs.getString("status"));
                    t.setDepartment(rs.getString("department"));
                    t.setSubject(rs.getString("subject"));
                    t.setRegisterDate(rs.getDate("register_date"));
                }
            }
        }

        return t;
    }

    public boolean updatePassword(int teacherId, String newPassword) throws Exception {
        boolean ok = false;

        String sql = "UPDATE teacher SET password = ? WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setInt(2, teacherId);

            ok = ps.executeUpdate() > 0;
        }

        return ok;
    }

    public List<teacherModel> getDeletedTeachers() {
        List<teacherModel> list = new ArrayList<>();

        String sql = """
    SELECT 
        t.id,
        t.name,
        t.email,
        t.password,
        t.status,
        t.course_id,
        t.subject_id,
        t.register_date,    
        t.delete_date      
    FROM teacher t
    LEFT JOIN course c ON t.course_id = c.id
    LEFT JOIN subject s ON t.subject_id = s.id
    WHERE t.status = 'DELETED' ORDER BY t.delete_date DESC
    """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                teacherModel t = new teacherModel();
                t.setTeacherId(rs.getInt("id"));
                t.setName(rs.getString("name"));
                t.setEmail(rs.getString("email"));
                t.setPassword(rs.getString("password"));
                t.setStatus(rs.getString("status"));
                t.setCourseId(rs.getInt("course_id"));
                t.setSubjectId(rs.getInt("subject_id"));
                t.setRegisterDate(rs.getDate("register_date"));
                t.setDeleteDate(rs.getDate("delete_date"));
                list.add(t);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void restoreTeacher(int teacherId) {
        String sql = """
        UPDATE teacher
        SET status = 'ACTIVE'
        WHERE id = ?
    """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}