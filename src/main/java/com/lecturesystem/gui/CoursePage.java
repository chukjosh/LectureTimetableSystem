package com.lecturesystem.gui;

import com.lecturesystem.models.Course;
import com.lecturesystem.models.Lecturer;

import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import java.util.ArrayList;
import java.util.List;

/** Page for managing courses and the lecturer assigned to each one. */
final class CoursePage extends ResourcePage {

    CoursePage(ApplicationContext context) {
        super(context, "Courses", "Create, view, update and remove courses.",
                "course", "courses", new String[]{"Code", "Title", "Units", "Students", "Lecturer"});
    }

    @Override
    protected int[] columnWidths() {
        return new int[]{90, 340, 70, 90, 190};
    }

    @Override
    protected List<Object[]> loadRows() {
        List<Object[]> rows = new ArrayList<>();
        for (Course course : context.service().courses()) {
            String lecturerName = course.getLecturer() == null ? "Unassigned" : course.getLecturer().getName();
            rows.add(new Object[]{course.getCode(), course.getTitle(), course.getCreditUnits(),
                    course.getStudentCount(), lecturerName});
        }
        return rows;
    }

    @Override
    protected void showAddForm() {
        List<Lecturer> lecturers = context.service().lecturers();
        if (lecturers.isEmpty()) {
            showBlockedMessage("Cannot add course", "Add a lecturer first.");
            return;
        }
        FormDialog form = new FormDialog(context.window(), "Add course", "Enter the course details and assign a lecturer.");
        JTextField code = form.addTextField("Course code", "");
        JTextField title = form.addTextField("Course title", "");
        JSpinner units = form.createInlineNumberField(3, 1, 10);
        JSpinner students = form.createInlineNumberField(50, 1, 100000);
        form.addInlineFields(new String[]{"Credit units", "Student count"}, new javax.swing.JComponent[]{units, students});
        JComboBox<Lecturer> lecturer = form.addChoiceField("Lecturer", lecturers, null);
        submit(form, "Course added.", () -> context.service().addCourse(new Course(
                code.getText(), title.getText(), FormDialog.readNumber(units), FormDialog.readNumber(students),
                (Lecturer) lecturer.getSelectedItem())));
    }

    @Override
    protected void showEditForm(String key) {
        Course course = context.service().findCourse(key);
        List<Lecturer> lecturers = context.service().lecturers();
        FormDialog form = new FormDialog(context.window(), "Edit course", "Update the details for " + course.getCode() + ".");
        form.addReadOnlyField("Course code", course.getCode());
        JTextField title = form.addTextField("Course title", course.getTitle());
        JSpinner units = form.createInlineNumberField(course.getCreditUnits(), 1, 10);
        JSpinner students = form.createInlineNumberField(course.getStudentCount(), 1, 100000);
        form.addInlineFields(new String[]{"Credit units", "Student count"}, new javax.swing.JComponent[]{units, students});
        JComboBox<Lecturer> lecturer = form.addChoiceField("Lecturer", lecturers, course.getLecturer());
        submit(form, "Course updated.", () -> context.service().updateCourse(key, title.getText(),
                FormDialog.readNumber(units), FormDialog.readNumber(students), (Lecturer) lecturer.getSelectedItem()));
    }

    @Override
    protected void deleteRecord(String key) {
        context.service().deleteCourse(key);
    }
}
