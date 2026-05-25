package examDAO;

import com.example.examproject.DBConnection;
import examModel.courseModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class courseDAO {

    private Connection con;

    public courseDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean addCourse(courseModel c) {
        boolean f = false;

        try {
            String sql = "INSERT INTO course(name) VALUES(?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, c.getName());

            int i = ps.executeUpdate();
            if (i == 1) {
                f = true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return f;
    }


    public List<courseModel> getAllCourses() {
        List<courseModel> list = new ArrayList<>();

        try {
            String sql = "SELECT * FROM course ORDER BY name";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                courseModel c = new courseModel();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));

                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean deleteCourse(int id) {
        boolean f = false;

        try {
            String sql = "DELETE FROM course WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            int i = ps.executeUpdate();
            if (i == 1) {
                f = true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return f;
    }

    public boolean canDeleteCourse(int id) {
        String[] queries = {
                "SELECT id FROM student WHERE course_id = ? LIMIT 1",
                "SELECT id FROM teacher WHERE course_id = ? LIMIT 1",
                "SELECT id FROM subject WHERE course_id = ? LIMIT 1",
                "SELECT id FROM examtype WHERE course_id = ? LIMIT 1"
        };

        try {
            for (String sql : queries) {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return false;
                        }
                    }
                }
            }
            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public String getCourseNameById(int id) {
        String sql = "SELECT name FROM course WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("name");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "_";
    }
}