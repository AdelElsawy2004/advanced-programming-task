package com.example.demo.Model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Date;

public class Student {

    private int id;
    private String name;
    private int age;
    private Boolean gender;
    @JsonProperty("GPA")
    private double GPA;
    private Date birth_date;

    public Student() {
    }

    public Student(int id, String name, int age, Boolean gender, double GPA, Date birth_date) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.GPA = GPA;
        this.birth_date = birth_date;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Boolean getGender() {
        return gender;
    }

    public void setGender(Boolean gender) {
        this.gender = gender;
    }

    public double getGPA() {
        return GPA;
    }

    public void setGPA(double GPA) {
        this.GPA = GPA;
    }

    public Date getBirth_date() {
        return birth_date;
    }

    public void setBirth_date(Date birth_date) {
        this.birth_date = birth_date;
    }
}
