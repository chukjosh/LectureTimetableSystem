package com.lecturesystem.services;
import com.lecturesystem.models.*; import com.lecturesystem.repositories.DataStore; import java.nio.file.Path; import java.time.LocalDate; import java.util.*;
public class TimetableService {
 private final DataStore db; private final Path path; private final ConflictResolver resolver=new ConflictResolver();
 public TimetableService(Path path){this.path=path;db=DataStore.load(path);} private void save(){db.save(path);}
 public List<Lecturer> lecturers(){return List.copyOf(db.lecturers());} public List<Course> courses(){return List.copyOf(db.courses());} public List<Venue> venues(){return List.copyOf(db.venues());} public List<Schedule>schedules(){return ScheduleSorter.natural(db.schedules());}
 public Lecturer findLecturer(String id){return db.lecturers().stream().filter(x->x.getId().equalsIgnoreCase(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Lecturer not found: "+id));}
 public Course findCourse(String id){return db.courses().stream().filter(x->x.getCode().equalsIgnoreCase(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Course not found: "+id));}
 public Venue findVenue(String id){return db.venues().stream().filter(x->x.getId().equalsIgnoreCase(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Venue not found: "+id));}
 public Schedule findSchedule(String id){return db.schedules().stream().filter(x->x.getId().equalsIgnoreCase(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Schedule not found: "+id));}
 public void addLecturer(Lecturer x){if(db.lecturers().stream().anyMatch(a->a.getId().equalsIgnoreCase(x.getId())))throw new IllegalArgumentException("Lecturer ID already exists.");db.lecturers().add(x);save();}
 public void updateLecturer(String id,String n,String d,String e){findLecturer(id).update(n,d,e);save();}
 public void deleteLecturer(String id){Lecturer x=findLecturer(id);if(db.courses().stream().anyMatch(c->x.equals(c.getLecturer()))||db.schedules().stream().anyMatch(s->x.equals(s.getLecturer())))throw new IllegalArgumentException("Lecturer is assigned to a course or schedule.");db.lecturers().remove(x);save();}
 public void addCourse(Course x){if(db.courses().stream().anyMatch(a->a.getCode().equalsIgnoreCase(x.getCode())))throw new IllegalArgumentException("Course code already exists.");if(x.getLecturer()!=null&&!db.lecturers().contains(x.getLecturer()))throw new IllegalArgumentException("Register lecturer first.");db.courses().add(x);save();}
 public void updateCourse(String id,String title,int units,int count,Lecturer l){Course c=findCourse(id);if(l!=null&&!db.lecturers().contains(l))throw new IllegalArgumentException("Unknown lecturer.");c.update(title,units,count,l);save();}
 public void deleteCourse(String id){Course c=findCourse(id);if(db.schedules().stream().anyMatch(s->c.equals(s.getCourse())))throw new IllegalArgumentException("Course has scheduled lectures.");db.courses().remove(c);save();}
 public void addVenue(Venue x){if(db.venues().stream().anyMatch(a->a.getId().equalsIgnoreCase(x.getId())))throw new IllegalArgumentException("Venue ID already exists.");db.venues().add(x);save();}
 public void updateVenue(String id,String name,int cap,String type){Venue v=findVenue(id);if(db.schedules().stream().anyMatch(s->s.getVenue().equals(v)&&s.getCourse().getStudentCount()>cap))throw new IllegalArgumentException("Capacity too small for an existing scheduled course.");v.update(name,cap,type);save();}
 public void deleteVenue(String id){Venue v=findVenue(id);if(db.schedules().stream().anyMatch(s->v.equals(s.getVenue())))throw new IllegalArgumentException("Venue has scheduled lectures.");db.venues().remove(v);save();}
 public List<String> conflicts(Schedule s){return resolver.findConflicts(s,db.schedules());}
 private void validateRefs(Schedule s){if(!db.courses().contains(s.getCourse())||!db.lecturers().contains(s.getLecturer())||!db.venues().contains(s.getVenue()))throw new IllegalArgumentException("Schedule must use registered course, lecturer and venue.");if(s.getCourse().getLecturer()!=null&&!s.getCourse().getLecturer().equals(s.getLecturer()))throw new IllegalArgumentException("Selected lecturer is not assigned to this course.");}
 public void addSchedule(Schedule s){if(db.schedules().stream().anyMatch(x->x.getId().equalsIgnoreCase(s.getId())))throw new IllegalArgumentException("Schedule ID already exists.");validateRefs(s);List<String>e=conflicts(s);if(!e.isEmpty())throw new IllegalArgumentException(String.join("\n",e));db.schedules().add(s);save();}
 public void updateSchedule(String id,Schedule s){Schedule old=findSchedule(id);if(!old.getId().equalsIgnoreCase(s.getId()))throw new IllegalArgumentException("Schedule ID cannot change.");validateRefs(s);List<String>e=conflicts(s);if(!e.isEmpty())throw new IllegalArgumentException(String.join("\n",e));old.update(s.getCourse(),s.getLecturer(),s.getVenue(),s.getDate(),s.getStartTime(),s.getEndTime());save();}
 public void deleteSchedule(String id){db.schedules().remove(findSchedule(id));save();}
 public List<Schedule> onDate(LocalDate d){return schedules().stream().filter(s->s.getDate().equals(d)).toList();}
 public List<Schedule> between(LocalDate a,LocalDate b){if(b.isBefore(a))throw new IllegalArgumentException("End date precedes start date.");return schedules().stream().filter(s->!s.getDate().isBefore(a)&&!s.getDate().isAfter(b)).toList();}
 public List<Schedule> forLecturer(String id){Lecturer l=findLecturer(id);return schedules().stream().filter(s->s.getLecturer().equals(l)).toList();}
 public List<Schedule> forVenue(String id){Venue v=findVenue(id);return schedules().stream().filter(s->s.getVenue().equals(v)).toList();}
 /** Removes every lecturer, course, venue and schedule. Used by the "Clear all data" button. */
 public void clearAll(){db.schedules().clear();db.courses().clear();db.lecturers().clear();db.venues().clear();save();}
}
