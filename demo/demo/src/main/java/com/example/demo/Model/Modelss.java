package com.example.demo.Model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Date;
import java.util.List;


class Department {
    String name;
    List<Student> students; // Aggregation

    public Department(String name, List<Student> students) {
        this.name = name;
        this.students = students;
    }
}



class Engine {
    public void start() {
        System.out.println("Engine started");
    }
}

class Car {
    private Engine engine; // Composition

    public Car() {
        engine = new Engine(); // created inside
    }

    public void startCar() {
        engine.start();
    }
}