package com.example.demo.Service;

import com.example.demo.DAO.DBContextApplication;
import com.example.demo.DAO.StudentDao;
import com.example.demo.Model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentServiceDao implements StudentDao {

    // mapper
    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student std = new Student();
        std.setId(rs.getInt("id"));
        std.setName(rs.getString("name"));
        std.setAge(rs.getInt("age"));
        std.setGender(rs.getBoolean("gender"));
        std.setGPA(rs.getDouble("GPA"));
        std.setBirth_date(rs.getDate("birth_date"));
        return std;
    }


    @Override
    public List<Student> findAll() {
        String query = "SELECT * FROM student";
        List<Student> students = new ArrayList<>();

        try (Connection con = DBContextApplication.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("findAll failed", e);
        }
        return students;
    }

    @Override
    public Student findById(int id) {
        if (id <= 0) return null;


        String query = "SELECT * FROM student WHERE id = ?";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(query)) {

            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return mapResultSetToStudent(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("findById failed", e);
        }
        return null;
    }

    @Override
    public void save(Student student) {
        if (student.getId() > 0) {
            update(student);
        } else {
            insert(student);
        }
    }

    private void insert(Student student) {
        String query = "INSERT INTO student (name, age, gender, birth_date, GPA) VALUES (?,?,?,?,?)";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(query)) {

            st.setString(1, student.getName());
            st.setInt(2, student.getAge());
            st.setBoolean(3, student.getGender());
            st.setDate(4, new java.sql.Date(student.getBirth_date().getTime()));
            st.setDouble(5, student.getGPA());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("insert student failed", e);
        }
    }

    private void update(Student student) {
        String query = "UPDATE student SET name=?, age=?, gender=?, birth_date=?, GPA=? WHERE id=?";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(query)) {

            st.setString(1, student.getName());
            st.setInt(2, student.getAge());
            st.setBoolean(3, student.getGender());
            st.setDate(4, new java.sql.Date(student.getBirth_date().getTime()));
            st.setDouble(5, student.getGPA());
            st.setInt(6, student.getId());
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("update student failed", e);
        }
    }

    @Override
    public void deleteById(int id) {
        if (id <= 0) return;

        String query = "DELETE FROM student WHERE id = ?";
        try (Connection con = DBContextApplication.getConnection();
             PreparedStatement st = con.prepareStatement(query)) {

            st.setInt(1, id);
            st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("deleteById failed", e);
        }
    }
}