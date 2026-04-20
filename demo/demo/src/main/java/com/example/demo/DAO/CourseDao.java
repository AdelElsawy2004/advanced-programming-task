package com.example.demo.DAO;

import com.example.demo.Model.Course;
import com.example.demo.Model.Student;

import java.util.List;

public interface CourseDao {
    List<Course> findAll();
    Course        findById(int id);
    void          save(Course course);
    void          deleteById(int id);
    void          enrollStudent(int courseId, int studentId);
    void          unenrollStudent(int courseId, int studentId);
    List<Student> getStudentsByCourse(int courseId);
    List<Course>  getCoursesByStudent(int studentId);

}
