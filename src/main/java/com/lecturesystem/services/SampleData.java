package com.lecturesystem.services;

import com.lecturesystem.models.Course;
import com.lecturesystem.models.Lecturer;
import com.lecturesystem.models.Schedule;
import com.lecturesystem.models.Venue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

/**
 * Example records for trying the application out.
 *
 * Lecturers, course codes, titles, credit units and course lecturers come from the
 * Computer Science Department course allocation list for 2026/2027 (first semester).
 * That list has no email addresses, venues, student numbers or times, so those are
 * invented examples. Where several lecturers share a course, the first one listed
 * is used as the course lecturer.
 *
 * Nothing is overwritten: records whose ID already exists are skipped, and a sample
 * lecture that would clash with an existing one is skipped too.
 */
public final class SampleData {

    private static final String DEPARTMENT = "Computer Science";

    /** How many records were added and how many were skipped. */
    public record Summary(int lecturersAdded, int coursesAdded, int venuesAdded, int schedulesAdded, int skipped) {
        public String describe() {
            return "Added " + lecturersAdded + " lecturers, " + coursesAdded + " courses, "
                    + venuesAdded + " venues and " + schedulesAdded + " lectures."
                    + (skipped > 0 ? "\n" + skipped + " sample records were skipped because they already exist or would clash." : "");
        }
    }

    private SampleData() {
    }

    // id, name
    private static final String[][] LECTURERS = {
            {"L001", "Prof. Enikuomehin"}, {"L002", "Prof. Aribisala"}, {"L003", "Prof. Rahman"},
            {"L004", "Dr. Zubair"}, {"L005", "Dr. Ajagbe"}, {"L006", "Dr. Odumabo"},
            {"L007", "Dr. Dosunmu"}, {"L008", "Dr. Oloyede"}, {"L009", "Dr. Okikiola"},
            {"L010", "Dr. Aiyeniko"}, {"L011", "Dr. Adedokun"}, {"L012", "Dr. Raji-Lawal"},
            {"L013", "Dr. Sotonwa"}, {"L014", "Dr. Adenowo"}, {"L015", "Mr. Asokere"},
            {"L016", "Mr. Lawal"}, {"L017", "Mr. Akintayo"}, {"L018", "Mr. Shanu"},
            {"L019", "Mr. Oke"}, {"L020", "Mrs. Orioke"}, {"L021", "Miss Mustapha"}
    };

    // code, title, credit units, student count (example), lecturer ID
    private static final String[][] COURSES = {
            {"CSC 101", "Introduction to Computing Sciences", "3", "300", "L001"},
            {"CSC 103", "Introduction To Computing", "2", "280", "L002"},
            {"COS 107", "Python Programming", "2", "250", "L002"},
            {"COS 105", "Introduction To Word Processing", "2", "250", "L003"},
            {"CSC 131", "Principle Of Programming Languages I", "2", "220", "L001"},
            {"IFT 219", "Digital Logic Design", "2", "160", "L010"},
            {"CSC 213", "Algorithm And Complexity Analysis", "2", "160", "L001"},
            {"CSC 205", "Operating System I", "3", "150", "L012"},
            {"CSC 207", "Computer Programming I", "3", "150", "L001"},
            {"CSC 217", "Fundamentals Of Digital Electronics", "2", "140", "L010"},
            {"CSC 221", "Data Structures", "3", "150", "L012"},
            {"CSC 215", "Software Practice I (VB)", "2", "140", "L004"},
            {"CSC 303", "Object Oriented Programming II (Java)", "3", "120", "L007"},
            {"CSC 327", "Data Management", "3", "120", "L002"},
            {"CSC 333", "Research Methodology And Technical Report Writing", "3", "110", "L013"},
            {"CSC 319", "Compiler Construction", "3", "100", "L013"},
            {"CSC 325", "Operating System II", "3", "100", "L012"},
            {"CSC 323", "Evolutionary Computation", "3", "60", "L003"},
            {"CSC 335", "Introduction To Formal Language And Automata Theory", "2", "70", "L009"},
            {"CSC 371", "Functional Programming", "2", "70", "L004"},
            {"CSC 405", "Ethics and Legal Issues In Computer Science", "2", "90", "L010"},
            {"CSC 497", "Final Year Project I", "3", "90", "L011"},
            {"INS 401", "Project Management", "2", "90", "L011"},
            {"CSC 437", "Artificial Intelligence", "2", "90", "L001"},
            {"CSC 427", "Computational Science and Numerical Methods", "3", "85", "L002"},
            {"CSC 419", "Statistical Computing", "3", "60", "L002"},
            {"CSC 429", "Modelling And Simulation", "3", "60", "L007"},
            {"CSC 439", "Statistical Processing Systems", "3", "60", "L003"},
            {"CSC 415", "Human Computer Interaction", "2", "60", "L010"}
    };

    // id, name, capacity, type (all example venues)
    private static final String[][] VENUES = {
            {"V001", "Main Auditorium", "500", "Auditorium"},
            {"V002", "Lecture Theatre 1", "300", "Lecture hall"},
            {"V003", "Lecture Theatre 2", "250", "Lecture hall"},
            {"V004", "Lecture Hall A", "200", "Lecture hall"},
            {"V005", "Lecture Hall B", "160", "Lecture hall"},
            {"V006", "Room 101", "120", "Classroom"},
            {"V007", "Room 102", "100", "Classroom"},
            {"V008", "Computer Lab 1", "80", "Laboratory"},
            {"V009", "Seminar Room", "60", "Seminar room"}
    };

    // schedule ID, course code, venue ID, day offset from Monday, start hour, end hour
    private static final String[][] SCHEDULES = {
            {"S001", "CSC 101", "V002", "0", "8", "10"},
            {"S002", "COS 107", "V003", "0", "10", "12"},
            {"S003", "CSC 303", "V006", "0", "12", "14"},
            {"S004", "CSC 205", "V004", "1", "8", "10"},
            {"S005", "CSC 221", "V004", "1", "10", "12"},
            {"S006", "CSC 325", "V007", "1", "12", "14"},
            {"S007", "CSC 437", "V005", "2", "9", "11"},
            {"S008", "CSC 319", "V007", "2", "11", "13"},
            {"S009", "CSC 333", "V006", "3", "8", "10"},
            {"S010", "CSC 371", "V008", "3", "10", "12"},
            {"S011", "CSC 427", "V005", "4", "9", "11"},
            {"S012", "CSC 497", "V004", "4", "11", "13"}
    };

    /** Adds the sample records through the normal service rules. */
    public static Summary load(TimetableService service) {
        int lecturersAdded = 0;
        int coursesAdded = 0;
        int venuesAdded = 0;
        int schedulesAdded = 0;
        int skipped = 0;

        for (String[] row : LECTURERS) {
            String surname = row[1].substring(row[1].lastIndexOf(' ') + 1).toLowerCase();
            Lecturer lecturer = new Lecturer(row[0], row[1], DEPARTMENT, surname + "@lasu.edu.ng");
            if (tryAdd(() -> service.addLecturer(lecturer))) {
                lecturersAdded++;
            } else {
                skipped++;
            }
        }
        for (String[] row : COURSES) {
            Lecturer lecturer = service.findLecturer(row[4]);
            Course course = new Course(row[0], row[1], Integer.parseInt(row[2]), Integer.parseInt(row[3]), lecturer);
            if (tryAdd(() -> service.addCourse(course))) {
                coursesAdded++;
            } else {
                skipped++;
            }
        }
        for (String[] row : VENUES) {
            Venue venue = new Venue(row[0], row[1], Integer.parseInt(row[2]), row[3]);
            if (tryAdd(() -> service.addVenue(venue))) {
                venuesAdded++;
            } else {
                skipped++;
            }
        }

        LocalDate monday = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        for (String[] row : SCHEDULES) {
            Course course = service.findCourse(row[1]);
            Schedule schedule = new Schedule(row[0], course, course.getLecturer(), service.findVenue(row[2]),
                    monday.plusDays(Integer.parseInt(row[3])),
                    LocalTime.of(Integer.parseInt(row[4]), 0), LocalTime.of(Integer.parseInt(row[5]), 0));
            if (tryAdd(() -> service.addSchedule(schedule))) {
                schedulesAdded++;
            } else {
                skipped++;
            }
        }
        return new Summary(lecturersAdded, coursesAdded, venuesAdded, schedulesAdded, skipped);
    }

    private static boolean tryAdd(Runnable addAction) {
        try {
            addAction.run();
            return true;
        } catch (IllegalArgumentException alreadyExistsOrClashes) {
            return false;
        }
    }
}
