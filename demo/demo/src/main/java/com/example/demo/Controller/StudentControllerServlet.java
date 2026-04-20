package com.example.demo.Controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.demo.Model.Student;
import com.example.demo.Service.StudentServiceImp;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/api/v1/students/*")
public class StudentControllerServlet extends HttpServlet {
private StudentServiceImp stdService;
private ObjectMapper mapper;
    @Override
    public void init(ServletConfig config) throws ServletException {
        stdService = new StudentServiceImp();
        mapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");

        String pathinfo = req.getPathInfo();
        if(pathinfo==null || pathinfo.equals("/")){
          List<Student> std=   stdService.findAll();

          mapper.writeValue(resp.getWriter(),std);
          resp.setStatus(HttpServletResponse.SC_OK);
        }else{
            //find by id
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        String pathInfo = req.getPathInfo();
        if(pathInfo==null || pathInfo.equals("/")){
            //insert
            Student std;
             std = mapper.readValue(req.getInputStream(),Student.class);
            stdService.save(std);
            resp.setStatus(HttpServletResponse.SC_OK);
            
        }
    }
}
