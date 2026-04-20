package com.example.demo.Service;

import com.example.demo.DAO.CourseDao;
import com.example.demo.DAO.DBContextApplication;
import com.example.demo.Model.Course;
import com.example.demo.Model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseServiceDao implements CourseDao {
    private Course mapCourseToObject(ResultSet rs) throws SQLException {
        Course c = new Course();
        c.setId(rs.getInt("id"));
        c.setCourseName(rs.getString("course_name"));
        c.setDescription(rs.getString("description"));
        return c;
    }

    private Student mapStudentToObject(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setName(rs.getString("name"));
        s.setAge(rs.getInt("age"));
        s.setGender(rs.getBoolean("gender"));
        s.setGPA(rs.getDouble("GPA"));
        s.setBirth_date(rs.getDate("birth_date"));
        return s;
    }



    @Override
    public List<Course> findAll() {
        String sql = "SELECT * FROM course";
        List<Course> list = new ArrayList<>();

        try (Connection con = DBContextApplication.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) list.add(mapCourseToObject(rs));
        } catch (SQLException e) {
            throw new RuntimeException("findAll courses failed", e);
        }
        return list;
    }

    @Override
    public Course findById(int id) {
        if (id <= 0) return null;

        String sql = "SELECT * FROM course WHERE id = ?";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return mapCourseToObject(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("findById course failed", e);
        }
        return null;
    }

    @Override
    public void save(Course course) {
        if (course.getId() > 0) {
            update(course);
        } else {
            insert(course);
        }
    }

    private void insert(Course course) {
        String sql = "INSERT INTO course (course_name, description) VALUES (?, ?)";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setString(1, course.getCourseName());
            st.setString(2, course.getDescription());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("insert course failed", e);
        }
    }

    private void update(Course course) {
        String sql = "UPDATE course SET course_name=?, description=? WHERE id=?";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setString(1, course.getCourseName());
            st.setString(2, course.getDescription());
            st.setInt(3, course.getId());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("update course failed", e);
        }
    }

    @Override
    public void deleteById(int id) {
        if (id <= 0) return;
        String sql = "DELETE FROM course WHERE id = ?";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, id);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("deleteById course failed", e);
        }
    }

    @Override
    public void enrollStudent(int courseId, int studentId) {
        // INSERT IGNORE prevents duplicate-key error if already enrolled
        String sql = "INSERT IGNORE INTO student_course (student_id, course_id) VALUES (?, ?)";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, studentId);
            st.setInt(2, courseId);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("enrollStudent failed", e);
        }
    }

    @Override
    public void unenrollStudent(int courseId, int studentId) {
        String sql = "DELETE FROM student_course WHERE student_id = ? AND course_id = ?";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, studentId);
            st.setInt(2, courseId);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("unenrollStudent failed", e);
        }
    }

    @Override
    public List<Student> getStudentsByCourse(int courseId) {
        String sql = """
                SELECT s.*
                FROM student s
                JOIN student_course sc ON s.id = sc.student_id
                WHERE sc.course_id = ?
                """;
        List<Student> students = new ArrayList<>();

        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, courseId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) students.add(mapStudentToObject(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("getStudentsByCourse failed", e);
        }
        return students;
    }

    @Override
    public List<Course> getCoursesByStudent(int studentId) {
        String sql = """
                SELECT c.*
                FROM course c
                JOIN student_course sc ON c.id = sc.course_id
                WHERE sc.student_id = ?
                """;
        List<Course> courses = new ArrayList<>();

        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {

            st.setInt(1, studentId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) courses.add(mapCourseToObject(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("getCoursesByStudent failed", e);
        }
        return courses;
    }
}
