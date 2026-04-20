package com.example.demo.Controller;

import com.example.demo.Model.Course;
import com.example.demo.Model.Student;
import com.example.demo.Service.CourseServiceDao;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/v1/courses/*")
public class CourseControllerServlet extends HttpServlet {

    private CourseServiceDao courseService;
    private ObjectMapper mapper;

    @Override
    public void init(ServletConfig config) throws ServletException {
        courseService = new CourseServiceDao();
        mapper = new ObjectMapper();
    }

    private void setResponse(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setContentType("application/json");
        resp.setStatus(status);
        mapper.writeValue(resp.getWriter(), body);
    }

    private String[] segments(String pathInfo) {
        if (pathInfo == null || pathInfo.equals("/")) return new String[]{};
        return pathInfo.substring(1).split("/");
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        try {
            // GET /api/v1/courses/
            if (seg.length == 0) {
                List<Course> all = courseService.findAll();
                setResponse(resp, HttpServletResponse.SC_OK, all);
                return;
            }

            // GET /api/v1/courses/student/{studentId}
            if (seg[0].equals("student") && seg.length == 2) {
                int studentId = Integer.parseInt(seg[1]);
                List<Course> courses = courseService.getCoursesByStudent(studentId);
                setResponse(resp, HttpServletResponse.SC_OK, courses);
                return;
            }

            int courseId = Integer.parseInt(seg[0]);

            // GET /api/v1/courses/{id}/students
            if (seg.length == 2 && seg[1].equals("students")) {
                List<Student> students = courseService.getStudentsByCourse(courseId);
                setResponse(resp, HttpServletResponse.SC_OK, students);
                return;
            }

            // GET /api/v1/courses/{id}
            Course course = courseService.findById(courseId);
            if (course != null) {
                setResponse(resp, HttpServletResponse.SC_OK, course);
            } else {
                setResponse(resp, HttpServletResponse.SC_NOT_FOUND, "Course not found");
            }

        } catch (NumberFormatException e) {
            setResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    // ── POST ─────────────────────────────────────────────────────────────────

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        try {
            // POST /api/v1/courses/   → create course
            if (seg.length == 0) {
                Course course = mapper.readValue(req.getInputStream(), Course.class);
                courseService.save(course);
                setResponse(resp, HttpServletResponse.SC_CREATED, "Course created");
                return;
            }

            // POST /api/v1/courses/{courseId}/enroll/{studentId}
            if (seg.length == 3 && seg[1].equals("enroll")) {
                int courseId  = Integer.parseInt(seg[0]);
                int studentId = Integer.parseInt(seg[2]);
                courseService.enrollStudent(courseId, studentId);
                setResponse(resp, HttpServletResponse.SC_OK, "Student enrolled");
                return;
            }

            setResponse(resp, HttpServletResponse.SC_NOT_FOUND, "Endpoint not found");

        } catch (NumberFormatException e) {
            setResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    // ── PUT ──────────────────────────────────────────────────────────────────

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        if (seg.length == 0) {
            setResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing course ID");
            return;
        }

        try {
            int courseId = Integer.parseInt(seg[0]);
            Course existing = courseService.findById(courseId);

            if (existing == null) {
                setResponse(resp, HttpServletResponse.SC_NOT_FOUND, "Course not found");
                return;
            }

            Course updated = mapper.readValue(req.getInputStream(), Course.class);
            updated.setId(courseId);
            courseService.save(updated);
            setResponse(resp, HttpServletResponse.SC_OK, "Course updated");

        } catch (NumberFormatException e) {
            setResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

    // ── DELETE ───────────────────────────────────────────────────────────────

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String[] seg = segments(req.getPathInfo());

        if (seg.length == 0) {
            setResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Missing ID");
            return;
        }

        try {
            int courseId = Integer.parseInt(seg[0]);

            // DELETE /api/v1/courses/{courseId}/enroll/{studentId}  → unenroll
            if (seg.length == 3 && seg[1].equals("enroll")) {
                int studentId = Integer.parseInt(seg[2]);
                courseService.unenrollStudent(courseId, studentId);
                setResponse(resp, HttpServletResponse.SC_OK, "Student unenrolled");
                return;
            }

            // DELETE /api/v1/courses/{id}  → delete course
            courseService.deleteById(courseId);
            setResponse(resp, HttpServletResponse.SC_OK, "Course deleted");

        } catch (NumberFormatException e) {
            setResponse(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid ID format");
        }
    }

}
