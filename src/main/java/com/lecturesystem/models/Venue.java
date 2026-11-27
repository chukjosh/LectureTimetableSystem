package com.lecturesystem.models;
import java.io.Serializable;
import java.util.Objects;
public class Venue implements Serializable {
 private static final long serialVersionUID=1L;
 private final String id; private String name,type; private int capacity;
 public Venue(String id,String name,int capacity,String type){if(id==null||id.isBlank())throw new IllegalArgumentException("Venue ID is required.");this.id=id.trim();update(name,capacity,type);}
 public void update(String name,int capacity,String type){if(name==null||name.isBlank())throw new IllegalArgumentException("Venue name is required.");if(capacity<1)throw new IllegalArgumentException("Capacity must be positive.");if(type==null||type.isBlank())throw new IllegalArgumentException("Venue type is required.");this.name=name.trim();this.capacity=capacity;this.type=type.trim();}
 public String getId(){return id;} public String getName(){return name;} public int getCapacity(){return capacity;} public String getType(){return type;}
 public String toString(){return name+" ("+capacity+" seats)";} public boolean equals(Object o){return o instanceof Venue v&&id.equalsIgnoreCase(v.id);} public int hashCode(){return Objects.hash(id.toLowerCase());}
}
