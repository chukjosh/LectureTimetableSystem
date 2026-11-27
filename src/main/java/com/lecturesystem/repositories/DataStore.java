package com.lecturesystem.repositories;
import com.lecturesystem.models.*; import java.io.*; import java.nio.file.*; import java.util.*;
public class DataStore implements Serializable {
 private static final long serialVersionUID=1L;
 private final List<Lecturer> lecturers=new ArrayList<>(); private final List<Course> courses=new ArrayList<>(); private final List<Venue> venues=new ArrayList<>(); private final List<Schedule> schedules=new ArrayList<>();
 public List<Lecturer> lecturers(){return lecturers;} public List<Course> courses(){return courses;} public List<Venue> venues(){return venues;} public List<Schedule> schedules(){return schedules;}
 public static DataStore load(Path p){if(!Files.exists(p))return new DataStore();try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(p))){Object o=in.readObject();if(o instanceof DataStore d)return d;throw new IOException("Unrecognised data file.");}catch(IOException|ClassNotFoundException e){throw new IllegalStateException("Could not load data: "+e.getMessage(),e);}}
 public void save(Path p){try{Path parent=p.toAbsolutePath().getParent();if(parent!=null)Files.createDirectories(parent);Path tmp=p.resolveSibling(p.getFileName()+".tmp");try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(tmp))){out.writeObject(this);}try{Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,p,StandardCopyOption.REPLACE_EXISTING);}}catch(IOException e){throw new IllegalStateException("Could not save data: "+e.getMessage(),e);}}
}
