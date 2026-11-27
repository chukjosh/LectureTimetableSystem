package com.lecturesystem.gui;

import com.lecturesystem.models.Lecturer;

import javax.swing.JTextField;
import java.util.ArrayList;
import java.util.List;

/** Page for creating, viewing, updating and deleting lecturers. */
final class LecturerPage extends ResourcePage {

    LecturerPage(ApplicationContext context) {
        super(context, "Lecturers", "Create, view, update and remove lecturers.",
                "lecturer", "lecturers", new String[]{"ID", "Name", "Department", "Email"});
    }

    @Override
    protected int[] columnWidths() {
        return new int[]{90, 200, 170, 250};
    }

    @Override
    protected List<Object[]> loadRows() {
        List<Object[]> rows = new ArrayList<>();
        for (Lecturer lecturer : context.service().lecturers()) {
            rows.add(new Object[]{lecturer.getId(), lecturer.getName(), lecturer.getDepartment(), lecturer.getEmail()});
        }
        return rows;
    }

    @Override
    protected void showAddForm() {
        FormDialog form = new FormDialog(context.window(), "Add lecturer", "Enter the lecturer's details.");
        JTextField id = form.addTextField("Lecturer ID", "");
        JTextField name = form.addTextField("Name", "");
        JTextField department = form.addTextField("Department", "Computer Science");
        JTextField email = form.addTextField("Email", "");
        submit(form, "Lecturer added.", () -> context.service().addLecturer(
                new Lecturer(id.getText(), name.getText(), department.getText(), email.getText())));
    }

    @Override
    protected void showEditForm(String key) {
        Lecturer lecturer = context.service().findLecturer(key);
        FormDialog form = new FormDialog(context.window(), "Edit lecturer", "Update the details for " + lecturer.getName() + ".");
        form.addReadOnlyField("Lecturer ID", lecturer.getId());
        JTextField name = form.addTextField("Name", lecturer.getName());
        JTextField department = form.addTextField("Department", lecturer.getDepartment());
        JTextField email = form.addTextField("Email", lecturer.getEmail());
        submit(form, "Lecturer updated.", () -> context.service().updateLecturer(
                key, name.getText(), department.getText(), email.getText()));
    }

    @Override
    protected void deleteRecord(String key) {
        context.service().deleteLecturer(key);
    }
}
