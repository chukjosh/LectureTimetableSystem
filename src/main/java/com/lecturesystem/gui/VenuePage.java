package com.lecturesystem.gui;

import com.lecturesystem.models.Venue;

import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import java.util.ArrayList;
import java.util.List;

/** Page for managing lecture venues and their seating capacity. */
final class VenuePage extends ResourcePage {

    private static final List<String> VENUE_TYPES =
            List.of("Lecture hall", "Classroom", "Laboratory", "Auditorium", "Seminar room");

    VenuePage(ApplicationContext context) {
        super(context, "Venues", "Create, view, update and remove venues.",
                "venue", "venues", new String[]{"ID", "Venue", "Capacity", "Type"});
    }

    @Override
    protected int[] columnWidths() {
        return new int[]{80, 220, 90, 160};
    }

    @Override
    protected List<Object[]> loadRows() {
        List<Object[]> rows = new ArrayList<>();
        for (Venue venue : context.service().venues()) {
            rows.add(new Object[]{venue.getId(), venue.getName(), venue.getCapacity(), venue.getType()});
        }
        return rows;
    }

    @Override
    protected void showAddForm() {
        FormDialog form = new FormDialog(context.window(), "Add venue", "Enter the venue details.");
        JTextField id = form.addTextField("Venue ID", "");
        JTextField name = form.addTextField("Venue name", "");
        JSpinner capacity = form.addNumberField("Capacity (seats)", 100, 1, 100000);
        JComboBox<String> type = form.addEditableChoiceField("Type", VENUE_TYPES, "Lecture hall");
        submit(form, "Venue added.", () -> context.service().addVenue(new Venue(
                id.getText(), name.getText(), FormDialog.readNumber(capacity), FormDialog.readEditableChoice(type))));
    }

    @Override
    protected void showEditForm(String key) {
        Venue venue = context.service().findVenue(key);
        FormDialog form = new FormDialog(context.window(), "Edit venue", "Update the details for " + venue.getName() + ".");
        form.addReadOnlyField("Venue ID", venue.getId());
        JTextField name = form.addTextField("Venue name", venue.getName());
        JSpinner capacity = form.addNumberField("Capacity (seats)", venue.getCapacity(), 1, 100000);
        JComboBox<String> type = form.addEditableChoiceField("Type", VENUE_TYPES, venue.getType());
        submit(form, "Venue updated.", () -> context.service().updateVenue(
                key, name.getText(), FormDialog.readNumber(capacity), FormDialog.readEditableChoice(type)));
    }

    @Override
    protected void deleteRecord(String key) {
        context.service().deleteVenue(key);
    }
}
