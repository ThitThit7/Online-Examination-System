package examDAO;

import com.example.examproject.DBConnection;
import examModel.subjectModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class subjectDAO {

    private Connection con;

    public subjectDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<subjectModel> getSubjectsByCourseId(int courseId) {
        List<subjectModel> list = new ArrayList<>();

        String sql = "SELECT * FROM subject WHERE course_id = ? ORDER BY name";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    subjectModel s = new subjectModel();
                    s.setId(rs.getInt("id"));
                    s.setCourseId(rs.getInt("course_id"));
                    s.setName(rs.getString("name"));
                    s.setTeacherId(rs.getInt("teacher_id"));
                    list.add(s);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public String getCourseNameById(int courseId) {
        String courseName = null;

        String sql = "SELECT name FROM course WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    courseName = rs.getString("name");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return courseName;
    }

    public subjectModel getSubjectById(int subjectId) {
        subjectModel s = null;

        String sql = "SELECT * FROM subject WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s = new subjectModel();
                    s.setId(rs.getInt("id"));
                    s.setName(rs.getString("name"));
                    s.setCourseId(rs.getInt("course_id"));
                    s.setTeacherId(rs.getInt("teacher_id"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return s;
    }

    public boolean addSubject(subjectModel s) {
        boolean ok = false;

        if (!existsCourse(s.getCourseId())) {
            return false;
        }

        Integer teacherId = s.getTeacherId();
        if (teacherId != null && !existsTeacher(teacherId)) {
            return false;
        }

        String sql = "INSERT INTO subject(course_id, name, teacher_id) VALUES(?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getCourseId());
            ps.setString(2, s.getName());
            ps.setObject(3, teacherId);

            ok = ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    public List<subjectModel> getAllSubjects() {
        List<subjectModel> list = new ArrayList<>();

        String sql = "SELECT * FROM subject ORDER BY name";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                subjectModel s = new subjectModel();
                s.setId(rs.getInt("id"));
                s.setCourseId(rs.getInt("course_id"));
                s.setName(rs.getString("name"));
                s.setTeacherId(rs.getInt("teacher_id"));
                list.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean deleteSubject(int id) {
        boolean ok = false;

        if (!canDeleteSubject(id)) {
            return false;
        }
        String sql = "DELETE FROM subject WHERE id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ok = ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    public boolean canDeleteSubject(int subjectId) {
        boolean ok = false;

        String sql = "SELECT COUNT(*) FROM examtype WHERE subject_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, subjectId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ok = rs.getInt(1) == 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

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

    public List<subjectModel> getSubjectsByDepartment(String departmentName) {
        List<subjectModel> list = new ArrayList<>();

        String sql = """
                SELECT s.id, s.course_id, c.name AS course_name, s.name, s.teacher_id
                FROM subject s
                JOIN course c ON s.course_id = c.id
                WHERE c.name = ?
                ORDER BY s.name
                """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, departmentName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    subjectModel s = new subjectModel();
                    s.setId(rs.getInt("id"));
                    s.setCourseId(rs.getInt("course_id"));
                    s.setCourseName(rs.getString("course_name"));
                    s.setName(rs.getString("name"));
                    s.setTeacherId(rs.getInt("teacher_id"));
                    list.add(s);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    private boolean existsCourse(int courseId) {
        boolean ok = false;

        String sql = "SELECT id FROM course WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                ok = rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }

    private boolean existsTeacher(int teacherId) {
        boolean ok = false;

        String sql = "SELECT COUNT(*) FROM teacher WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ok = rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ok;
    }
}