package com.lecturesystem.models;
import java.io.Serializable;
import java.util.Objects;
public class Lecturer implements Serializable {
 private static final long serialVersionUID=1L;
 private final String id; private String name,department,email;
 public Lecturer(String id,String name,String department,String email){this.id=req(id,"ID");update(name,department,email);}
 private static String req(String s,String label){if(s==null||s.isBlank())throw new IllegalArgumentException(label+" is required.");return s.trim();}
 public void update(String n,String d,String e){name=req(n,"Name");department=req(d,"Department");email=req(e,"Email");}
 public String getId(){return id;} public String getName(){return name;} public String getDepartment(){return department;} public String getEmail(){return email;}
 public String toString(){return id+" — "+name;}
 public boolean equals(Object o){return o instanceof Lecturer l&&id.equalsIgnoreCase(l.id);} public int hashCode(){return Objects.hash(id.toLowerCase());}
}
