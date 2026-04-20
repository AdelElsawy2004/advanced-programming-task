package com.example.demo.Service;

import com.example.demo.DAO.DBContextApplication;
import com.example.demo.DAO.IStudentService;
import com.example.demo.Model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentServiceImp implements IStudentService {

   private Connection _con;
   public StudentServiceImp(){
       _con = DBContextApplication.getConnection();
   }
    @Override
    public List<Student> findAll() {
        String query = "SELECT * FROM student";
        PreparedStatement st = null;

        try {
            st = _con.prepareStatement(query);
        ResultSet res = st.executeQuery(query);
        List<Student> std = new ArrayList<>();
        while (res.next()){
            Student _st = new Student();
            _st.setId(res.getInt("id"));
            _st.setAge(res.getInt("age"));
            _st.setName(res.getString("name"));
            _st.setGPA(res.getDouble("GPA"));
            _st.setGender(res.getBoolean("gender"));
            _st.setBirth_date(res.getDate("birth_date"));
            std.add(_st);
        }
            return std;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Student findById(int id) {
        return null;
    }
public void save(Student student){
     if(student.getId()>0){
        //update
        String query = "Update student set age=?,gender=?,name=?,birth_date=?,GPA=? where id =?";

        try(Connection _con = DBContextApplication.getConnection();PreparedStatement st= _con.prepareStatement(query)) {
            st.setInt(1,student.getAge());
            st.setBoolean(2,student.getGender());
            st.setDate(4,new java.sql.Date(student.getBirth_date().getTime()));
            st.setString(3,student.getName());
            st.setDouble(5,student.getGPA());
            st.setInt(6,student.getId());
            st.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
     else{
        //create
        String query = "INSERT INTO STUDENT (age,gender,name,birth_date,GPA) VALUES (?,?,?,?,?)";
        //try-with resources
        try(Connection _con = DBContextApplication.getConnection();PreparedStatement st= _con.prepareStatement(query)) {

            st.setInt(1,student.getAge());
            st.setBoolean(2,student.getGender());
st.setString(3,student.getName());
st.setDate(4,new java.sql.Date(student.getBirth_date().getTime()) );
st.setDouble(5,student.getGPA());
st.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}


@Override
    public void deleteById(int id) {

    }
}
