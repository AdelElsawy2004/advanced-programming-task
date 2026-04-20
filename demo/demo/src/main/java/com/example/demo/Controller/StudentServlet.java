package com.example.demo.Controller;

import com.example.demo.Model.Course;
import com.example.demo.Service.CourseServiceDao;
import com.example.demo.Service.StudentServiceDao;
import com.example.demo.Model.Student;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Student REST API
 *
 *  GET    /api/v1/student/              → list all students
 *  GET    /api/v1/student/{id}          → get by id
 *  POST   /api/v1/student/              → create student
 *  PUT    /api/v1/student/{id}          → update student
 *  DELETE /api/v1/student/{id}          → delete student
 *
 *  GET    /api/v1/student/{id}/courses  → courses enrolled by this student
 */
@WebServlet("/api/v1/student/*")
public class StudentServlet extends HttpServlet {

    private ObjectMapper mapper;
    private StudentServiceDao studentService;
    private CourseServiceDao  courseService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        mapper        = new ObjectMapper();
        studentService = new StudentServiceDao();
        courseService  = new CourseServiceDao();
    }

    // ── utility ──────────────────────────────────────────────────────────────

    private void json(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setContentType("application/json");
        resp.setStatus(status);
        mapper.writeValue(resp.getWriter(), body);
    }

    private String[] segments(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) return new String[]{};
        return pathInfo.substring(1).split("/");
    }

    // ── GET ──────────────────────────────────────────────────────────────────

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        try {
            // GET /api/v1/student/
            if (seg.length == 0) {
                json(resp, HttpServletResponse.SC_OK, studentService.findAll());
                return;
            }

            int id = Integer.parseInt(seg[0]);

            // GET /api/v1/student/{id}/courses
            if (seg.length == 2 && seg[1].equals("courses")) {
                List<Course> courses = courseService.getCoursesByStudent(id);
                json(resp, HttpServletResponse.SC_OK, courses);
                return;
            }

            // GET /api/v1/student/{id}
            Student student = studentService.findById(id);
            if (student != null) {
                json(resp, HttpServletResponse.SC_OK, student);
            } else {
                json(resp, HttpServletResponse.SC_NOT_FOUND, "Student not found");
            }

        } catch (NumberFormatException e) {
            json(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    // ── POST ─────────────────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        if (seg.length == 0) {
            Student std = mapper.readValue(req.getInputStream(), Student.class);
            studentService.save(std);
            json(resp, HttpServletResponse.SC_CREATED, "Student created");
        } else {
            json(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint not found");
        }
    }

    // ── PUT ──────────────────────────────────────────────────────────────────

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        if (seg.length == 0) {
            json(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing student ID");
            return;
        }

        try {
            int id = Integer.parseInt(seg[0]);
            Student existing = studentService.findById(id);

            if (existing == null) {
                json(resp, HttpServletResponse.SC_NOT_FOUND, "Student not found");
                return;
            }

            Student updated = mapper.readValue(req.getInputStream(), Student.class);
            updated.setId(id);
            studentService.save(updated);
            json(resp, HttpServletResponse.SC_OK, "Student updated");

        } catch (NumberFormatException e) {
            json(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        if (seg.length == 0) {
            json(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing student ID");
            return;
        }

        try {
            int id = Integer.parseInt(seg[0]);
            studentService.deleteById(id);
            json(resp, HttpServletResponse.SC_OK, "Student deleted");
        } catch (NumberFormatException e) {
            json(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }
}