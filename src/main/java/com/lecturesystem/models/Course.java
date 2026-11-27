package com.lecturesystem.models;
import java.io.Serializable;
import java.util.Objects;
public class Course implements Serializable {
 private static final long serialVersionUID=1L;
 private final String code; private String title; private int creditUnits,studentCount; private Lecturer lecturer;
 public Course(String code,String title,int units,int count,Lecturer lecturer){if(code==null||code.isBlank())throw new IllegalArgumentException("Course code is required.");this.code=code.trim().toUpperCase();update(title,units,count,lecturer);}
 public void update(String title,int units,int count,Lecturer lecturer){if(title==null||title.isBlank())throw new IllegalArgumentException("Title is required.");if(units<1||units>10)throw new IllegalArgumentException("Credit units must be 1–10.");if(count<1)throw new IllegalArgumentException("Student count must be positive.");this.title=title.trim();creditUnits=units;studentCount=count;this.lecturer=lecturer;}
 public String getCode(){return code;} public String getTitle(){return title;} public int getCreditUnits(){return creditUnits;} public int getStudentCount(){return studentCount;} public Lecturer getLecturer(){return lecturer;}
 public String toString(){return code+" — "+title;} public boolean equals(Object o){return o instanceof Course c&&code.equalsIgnoreCase(c.code);} public int hashCode(){return Objects.hash(code.toLowerCase());}
}
