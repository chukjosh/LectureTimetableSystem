package com.lecturesystem.models;
import java.io.Serializable;
import java.time.*;
public class Schedule implements Comparable<Schedule>,Serializable {
 private static final long serialVersionUID=1L;
 private final String id; private Course course; private Lecturer lecturer; private Venue venue; private LocalDate date; private LocalTime startTime,endTime;
 public Schedule(String id,Course c,Lecturer l,Venue v,LocalDate d,LocalTime start,LocalTime end){if(id==null||id.isBlank())throw new IllegalArgumentException("Schedule ID is required.");this.id=id.trim();update(c,l,v,d,start,end);}
 public void update(Course c,Lecturer l,Venue v,LocalDate d,LocalTime start,LocalTime end){if(c==null||l==null||v==null||d==null||start==null||end==null)throw new IllegalArgumentException("All schedule fields are required.");if(!end.isAfter(start))throw new IllegalArgumentException("End time must be after start time.");if(Duration.between(start,end).toMinutes()<15)throw new IllegalArgumentException("Lecture must last at least 15 minutes.");course=c;lecturer=l;venue=v;date=d;startTime=start;endTime=end;}
 public String getId(){return id;} public Course getCourse(){return course;} public Lecturer getLecturer(){return lecturer;} public Venue getVenue(){return venue;} public LocalDate getDate(){return date;} public LocalTime getStartTime(){return startTime;} public LocalTime getEndTime(){return endTime;}
 public int compareTo(Schedule x){int n=date.compareTo(x.date);if(n==0)n=startTime.compareTo(x.startTime);if(n==0)n=id.compareToIgnoreCase(x.id);return n;}
 public String toString(){return date+" | "+startTime+"–"+endTime+" | "+course.getCode()+" | "+lecturer.getName()+" | "+venue.getName();}
}
