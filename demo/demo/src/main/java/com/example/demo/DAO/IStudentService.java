package com.example.demo.DAO;

import com.example.demo.Model.Student;

import java.util.List;

public interface IStudentService {

    //findall
    List<Student> findAll();
    //findbyid
    Student findById(int id);
    //update
    void save(Student student);
    //delete
    void deleteById(int id);
    //create
}
