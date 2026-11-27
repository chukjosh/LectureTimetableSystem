package com.lecturesystem.services;
import com.lecturesystem.models.Schedule; import java.util.*;
public final class ScheduleSorter {
 private ScheduleSorter(){}
 private static List<Schedule> sort(Collection<Schedule> src,Comparator<Schedule> c){List<Schedule> x=new ArrayList<>(src);x.sort(c);return x;}
 public static List<Schedule> natural(Collection<Schedule> src){List<Schedule>x=new ArrayList<>(src);Collections.sort(x);return x;}
 public static List<Schedule> byCourse(Collection<Schedule>s){return sort(s,Comparator.comparing(x->x.getCourse().getCode()));}
 public static List<Schedule> byVenue(Collection<Schedule>s){return sort(s,Comparator.comparing((Schedule x)->x.getVenue().getName(),String.CASE_INSENSITIVE_ORDER).thenComparing(Schedule::getDate).thenComparing(Schedule::getStartTime));}
 public static List<Schedule> byLecturer(Collection<Schedule>s){return sort(s,Comparator.comparing((Schedule x)->x.getLecturer().getName(),String.CASE_INSENSITIVE_ORDER).thenComparing(Schedule::getDate).thenComparing(Schedule::getStartTime));}
}
