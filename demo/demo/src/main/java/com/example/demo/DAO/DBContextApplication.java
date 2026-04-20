package com.example.demo.DAO;

import com.example.demo.Model.Course;
import com.example.demo.Model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//jdbc:mysql://127.0.0.1:3306/jdbc_university
public class DBContextApplication {
private static final String HOST ="127.0.0.1";
private static final String DB_NAME ="studentUni";
private static final int PORT = 3306;
private static final String USERNAME="root";
private static final String PASSWORD = "Root123@#$";

public static Connection getConnection(){
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(String.format("jdbc:mysql://%s:%d/%s",HOST,PORT,DB_NAME),
                USERNAME,
                PASSWORD);
    } catch (SQLException | ClassNotFoundException e) {
        e.printStackTrace();
    }
    return null;
}

}
