package examDAO;

import com.example.examproject.DBConnection;
import examModel.studentModel;
import examModel.studentRegModel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class studentRegDAO {

    private Connection con;

    public studentRegDAO() {
        try {
            con = DBConnection.getConnection();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean insertWithSubjects(studentRegModel s, List<Integer> subjectIds) throws Exception {
        boolean ok = false;

        String regSql = "INSERT INTO student_registration(name, email, password, course_id, status, date_of_birth, year) " +
                "VALUES(?,?,?,?,?,?,?)";

        String subSql = "INSERT INTO student_registration_subject(registration_id, subject_id) VALUES(?, ?)";

        con.setAutoCommit(false); //to save after success both regSql and subSql

        try (PreparedStatement psReg = con.prepareStatement(regSql, Statement.RETURN_GENERATED_KEYS);//inserted registration stu_id to reg_sub_id
             PreparedStatement psSub = con.prepareStatement(subSql)) {

            psReg.setString(1, s.getName());
            psReg.setString(2, s.getEmail());
            psReg.setString(3, s.getPassword());
            psReg.setInt(4, s.getCourseId());
            psReg.setString(5, s.getStatus());
            psReg.setDate(6, s.getDate_of_birth());
            psReg.setString(7, s.getYear());

            int row = psReg.executeUpdate();
            if (row != 1) {
                con.rollback(); //to undo when one sql occurs error
                return false;
            }

            int regId;
            try (ResultSet rs = psReg.getGeneratedKeys()) {
                if (!rs.next()) {
                    con.rollback();
                    return false;
                }
                regId = rs.getInt(1);
            }

            for (Integer subjectId : subjectIds) {
                psSub.setInt(1, regId);
                psSub.setInt(2, subjectId);
                psSub.addBatch();
            }

            psSub.executeBatch();

            con.commit(); //to save if all success
            ok = true;

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }

        return ok;
    }

    public boolean delete(String name) {
        boolean ok = false;

        String getRegSql = """
        SELECT id
        FROM student_registration
        WHERE name = ? AND status = 'PENDING'
        ORDER BY id DESC
        LIMIT 1
    """;

        String deleteRegSubjectsSql = """
        DELETE FROM student_registration_subject
        WHERE registration_id = ?
    """;

        String deleteRegSql = """
        DELETE FROM student_registration
        WHERE id = ?
    """;

        try {
            con.setAutoCommit(false);

            try {
                int regId = -1;

                try (PreparedStatement psSelect = con.prepareStatement(getRegSql)) {
                    psSelect.setString(1, name);

                    try (ResultSet rs = psSelect.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        regId = rs.getInt("id");
                    }
                }

                try (PreparedStatement psDeleteSub = con.prepareStatement(deleteRegSubjectsSql)) {
                    psDeleteSub.setInt(1, regId);
                    psDeleteSub.executeUpdate();
                }

                try (PreparedStatement psDeleteReg = con.prepareStatement(deleteRegSql)) {
                    psDeleteReg.setInt(1, regId);
                    int deleted = psDeleteReg.executeUpdate();

                    if (deleted == 1) {
                        con.commit();
                        ok = true;
                    } else {
                        con.rollback();
                    }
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

    public boolean approveStudent(String name) {
        boolean ok = false;

        String getRegIdSql = "SELECT id FROM student_registration WHERE name=? AND status='PENDING' LIMIT 1";

        String insertStudentSql =
                "INSERT INTO student(name,email,password,course_id,status,date_of_birth,year) " +
                        "SELECT name,email,password,course_id,'ACTIVE',date_of_birth,year " +
                        "FROM student_registration WHERE id=?";

        String insertStudentSubjectsSql =
                "INSERT INTO student_subject(student_id, subject_id) " +
                        "SELECT ?, subject_id FROM student_registration_subject WHERE registration_id=?";

        String deleteRegSubjectsSql =
                "DELETE FROM student_registration_subject WHERE registration_id=?";

        String deleteRegSql =
                "DELETE FROM student_registration WHERE id=?";

        try {
            con.setAutoCommit(false);

            try {
                //get regId from name
                int regId = -1;
                try (PreparedStatement ps = con.prepareStatement(getRegIdSql)) {
                    ps.setString(1, name);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        regId = rs.getInt("id");
                    } else {
                        con.rollback();
                        return false;
                    }
                }

                //insert student
                int newStudentId = -1;
                try (PreparedStatement ps1 = con.prepareStatement(insertStudentSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps1.setInt(1, regId);
                    int inserted = ps1.executeUpdate();

                    if (inserted != 1) {
                        con.rollback();
                        return false;
                    }

                    ResultSet rs = ps1.getGeneratedKeys();
                    if (rs.next()) {
                        newStudentId = rs.getInt(1);
                    }

                    if (newStudentId == -1) {
                        con.rollback();
                        return false;
                    }
                }

                //insert subjects
                try (PreparedStatement ps2 = con.prepareStatement(insertStudentSubjectsSql)) {
                    ps2.setInt(1, newStudentId);
                    ps2.setInt(2, regId);
                    ps2.executeUpdate();
                }

                //delete reg subjects
                try (PreparedStatement ps3 = con.prepareStatement(deleteRegSubjectsSql)) {
                    ps3.setInt(1, regId);
                    ps3.executeUpdate();
                }

                //delete registration
                try (PreparedStatement ps4 = con.prepareStatement(deleteRegSql)) {
                    ps4.setInt(1, regId);
                    int deleted = ps4.executeUpdate();

                    if (deleted == 1) {
                        con.commit();
                        ok = true;
                    } else {
                        con.rollback();
                    }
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

    public List<studentRegModel> getAllPendingStudents() {
        List<studentRegModel> list = new ArrayList<>();
        try {
            String sql = "SELECT * FROM student_registration WHERE status='PENDING'";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                studentRegModel t = new studentRegModel();
                t.setId(rs.getInt("id"));
                t.setName(rs.getString("name"));
                t.setEmail(rs.getString("email"));
                t.setPassword(rs.getString("password"));
                t.setCourseId(rs.getInt("course_id"));
                t.setStatus(rs.getString("status"));
                t.setDate_of_birth(rs.getDate("date_of_birth"));
                t.setRegisterDate(rs.getDate("register_date"));
                t.setYear(rs.getString("year"));
                list.add(t);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getTotalPendingStudents() {
        int total = 0;

        try {

            String sql = "SELECT COUNT(*) FROM student_registration WHERE status IN ('PENDING','UPDATE')";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                total = rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return total;
    }

    public String getSubjectsByRegistrationId(int regId) {
        StringBuilder subjects = new StringBuilder();

        try {
            String sql = """
            SELECT s.name
            FROM student_registration_subject rs
            JOIN subject s ON s.id = rs.subject_id
            WHERE rs.registration_id = ?
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, regId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                if (subjects.length() > 0) {
                    subjects.append(", ");
                }
                subjects.append(rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return subjects.toString();
    }

    public String getSubjectsByStudentId(int studentId) {
        StringBuilder subjects = new StringBuilder();

        try {
            String sql = """
            SELECT s.name
            FROM student_subject ss
            JOIN subject s ON s.id = ss.subject_id
            WHERE ss.student_id = ?
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, studentId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                if (subjects.length() > 0) {
                    subjects.append(", ");
                }
                subjects.append(rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return subjects.toString();
    }

    public boolean requestProfileUpdate(studentModel s) {
        boolean ok = false;

        String checkSql = """
        SELECT id
        FROM student_registration
        WHERE student_id = ? AND status = 'UPDATE'
    """;

        String insertSql = """
        INSERT INTO student_registration
        (student_id, name, email, password, course_id, status, date_of_birth, year)
        VALUES (?, ?, ?, ?, ?, 'UPDATE', ?, ?)
    """;

        String updateSql = """
        UPDATE student_registration
        SET name = ?, email = ?, password = ?, course_id = ?, date_of_birth = ?, year = ?
        WHERE student_id = ? AND status = 'UPDATE'
    """;

        try {
            con.setAutoCommit(false);

            try {
                boolean exists = false;

                try (PreparedStatement psCheck = con.prepareStatement(checkSql)) {
                    psCheck.setInt(1, s.getStudentId());
                    ResultSet rs = psCheck.executeQuery();

                    if (rs.next()) {
                        exists = true;
                    }
                }

                if (exists) {
                    // UPDATE existing row
                    try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
                        psUpdate.setString(1, s.getName());
                        psUpdate.setString(2, s.getEmail());
                        psUpdate.setString(3, s.getPassword());
                        psUpdate.setInt(4, s.getCourseId());
                        psUpdate.setDate(5, s.getDate_of_birth());
                        psUpdate.setString(6, s.getYear());
                        psUpdate.setInt(7, s.getStudentId());

                        ok = psUpdate.executeUpdate() > 0;
                    }

                } else {
                    try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                        psInsert.setInt(1, s.getStudentId());
                        psInsert.setString(2, s.getName());
                        psInsert.setString(3, s.getEmail());
                        psInsert.setString(4, s.getPassword());
                        psInsert.setInt(5, s.getCourseId());
                        psInsert.setDate(6, s.getDate_of_birth());
                        psInsert.setString(7, s.getYear());

                        ok = psInsert.executeUpdate() > 0;
                    }
                }

                con.commit();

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

    public List<studentRegModel> getAllPendingUpdateRequests() {
        List<studentRegModel> list = new ArrayList<>();

        String sql = """
        SELECT sr.id,
               sr.student_id,
               sr.name,
               sr.email,
               sr.password,
               sr.course_id,
               sr.status,
               sr.date_of_birth,
               sr.year,
               st.register_date AS register_date
        FROM student_registration sr
        JOIN student st ON st.id = sr.student_id
        WHERE sr.status = 'UPDATE'
        ORDER BY sr.id DESC
    """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                studentRegModel s = new studentRegModel();
                s.setId(rs.getInt("id"));
                s.setStudentId(rs.getInt("student_id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                s.setPassword(rs.getString("password"));
                s.setCourseId(rs.getInt("course_id"));
                s.setStatus(rs.getString("status"));
                s.setDate_of_birth(rs.getDate("date_of_birth"));
                s.setYear(rs.getString("year"));
                s.setRegisterDate(rs.getDate("register_date"));
                list.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean approveStudentProfileUpdate(String name) {
        boolean ok = false;

        String getRegSql = """
        SELECT id, student_id, name, email, password, course_id, date_of_birth, year
        FROM student_registration
        WHERE name = ? AND status = 'UPDATE'
        ORDER BY id DESC
        LIMIT 1
    """;

        String updateStudentSql = """
        UPDATE student
        SET name = ?, email = ?, password = ?, course_id = ?, date_of_birth = ?, year = ?
        WHERE id = ?
    """;

        String deleteRegSql = """
        DELETE FROM student_registration
        WHERE id = ?
    """;

        String deleteRegSubjectsSql = """
        DELETE FROM student_registration_subject
        WHERE registration_id = ?
    """;

        try {
            con.setAutoCommit(false);

            try {
                int regId = -1;
                int studentId = -1;
                String regName;
                String email;
                String password;
                int courseId;
                Date dob;
                String year;

                try (PreparedStatement psSelect = con.prepareStatement(getRegSql)) {
                    psSelect.setString(1, name);

                    try (ResultSet rs = psSelect.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        regId = rs.getInt("id");
                        studentId = rs.getInt("student_id");
                        regName = rs.getString("name");
                        email = rs.getString("email");
                        password = rs.getString("password");
                        courseId = rs.getInt("course_id");
                        dob = rs.getDate("date_of_birth");
                        year = rs.getString("year");
                    }
                }

                try (PreparedStatement psUpdateStudent = con.prepareStatement(updateStudentSql)) {
                    psUpdateStudent.setString(1, regName);
                    psUpdateStudent.setString(2, email);
                    psUpdateStudent.setString(3, password);
                    psUpdateStudent.setInt(4, courseId);
                    psUpdateStudent.setDate(5, dob);
                    psUpdateStudent.setString(6, year);
                    psUpdateStudent.setInt(7, studentId);

                    int updated = psUpdateStudent.executeUpdate();
                    if (updated != 1) {
                        con.rollback();
                        return false;
                    }
                }

                try (PreparedStatement psDeleteSubjects = con.prepareStatement(deleteRegSubjectsSql)) {
                    psDeleteSubjects.setInt(1, regId);
                    psDeleteSubjects.executeUpdate();
                }

                try (PreparedStatement psDeleteReg = con.prepareStatement(deleteRegSql)) {
                    psDeleteReg.setInt(1, regId);
                    int deleted = psDeleteReg.executeUpdate();

                    if (deleted == 1) {
                        con.commit();
                        ok = true;
                    } else {
                        con.rollback();
                    }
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

    public boolean rejectStudentProfileUpdate(String name) {
        boolean ok = false;

        String getRegSql = """
        SELECT id
        FROM student_registration
        WHERE name = ? AND status = 'UPDATE'
        ORDER BY id DESC
        LIMIT 1
    """;

        String deleteRegSubjectsSql = """
        DELETE FROM student_registration_subject
        WHERE registration_id = ?
    """;

        String deleteRegSql = """
        DELETE FROM student_registration
        WHERE id = ?
    """;

        try {
            con.setAutoCommit(false);

            try {
                int regId = -1;

                try (PreparedStatement psSelect = con.prepareStatement(getRegSql)) {
                    psSelect.setString(1, name);

                    try (ResultSet rs = psSelect.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        regId = rs.getInt("id");
                    }
                }

                try (PreparedStatement psDeleteSub = con.prepareStatement(deleteRegSubjectsSql)) {
                    psDeleteSub.setInt(1, regId);
                    psDeleteSub.executeUpdate();
                }

                try (PreparedStatement psDeleteReg = con.prepareStatement(deleteRegSql)) {
                    psDeleteReg.setInt(1, regId);
                    int deleted = psDeleteReg.executeUpdate();

                    if (deleted == 1) {
                        con.commit();
                        ok = true;
                    } else {
                        con.rollback();
                    }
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

}