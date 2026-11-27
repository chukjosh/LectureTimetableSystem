package com.lecturesystem.services;
import com.lecturesystem.models.Schedule; import java.util.*;
public class ConflictResolver {
 public List<String> findConflicts(Schedule candidate,Collection<Schedule> existing){
  List<String> issues=new ArrayList<>();
  if(candidate.getCourse().getStudentCount()>candidate.getVenue().getCapacity())issues.add("Venue capacity exceeded: "+candidate.getCourse().getStudentCount()+" students; capacity is "+candidate.getVenue().getCapacity()+".");
  for(Schedule old:existing){if(old.getId().equalsIgnoreCase(candidate.getId())||!old.getDate().equals(candidate.getDate()))continue;
   boolean overlap=candidate.getStartTime().isBefore(old.getEndTime())&&candidate.getEndTime().isAfter(old.getStartTime());
   if(!overlap)continue;
   if(old.getLecturer().equals(candidate.getLecturer()))issues.add("Lecturer clash: "+candidate.getLecturer().getName()+" is teaching "+old.getCourse().getCode()+" from "+old.getStartTime()+" to "+old.getEndTime()+".");
   if(old.getVenue().equals(candidate.getVenue()))issues.add("Venue clash: "+candidate.getVenue().getName()+" is allocated to "+old.getCourse().getCode()+" from "+old.getStartTime()+" to "+old.getEndTime()+".");
  } return issues;
 }
}
