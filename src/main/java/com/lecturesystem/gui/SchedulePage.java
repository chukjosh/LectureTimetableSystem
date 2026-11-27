package com.lecturesystem.gui;

import com.lecturesystem.models.Course;
import com.lecturesystem.models.Lecturer;
import com.lecturesystem.models.Schedule;
import com.lecturesystem.models.Venue;
import com.lecturesystem.services.ScheduleSorter;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Timetable page. Every schedule is checked for lecturer clashes, venue clashes and
 * venue capacity before it is saved. The page can be sorted and shown as a daily or
 * seven day view.
 */
final class SchedulePage extends ResourcePage {

    private enum SortOrder {
        DATE_AND_TIME("Date and time"),
        COURSE("Course"),
        LECTURER("Lecturer"),
        VENUE("Venue");

        private final String label;

        SortOrder(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private enum ViewMode { ALL, DAILY, WEEKLY }

    private SortOrder sortOrder = SortOrder.DATE_AND_TIME;
    private ViewMode viewMode = ViewMode.ALL;
    private LocalDate viewStartDate = LocalDate.now();
    private final JLabel viewDescription = new JLabel();

    SchedulePage(ApplicationContext context) {
        super(context, "Timetable and Conflicts", "Clashes are checked before every save.",
                "lecture", "lectures", new String[]{"ID", "Date", "Start", "End", "Course", "Lecturer", "Venue"});
        addViewControls();
        updateViewDescription();
    }

    @Override
    protected boolean headerSortingEnabled() {
        return false;
    }

    @Override
    protected String emptyStateMessage() {
        return viewMode == ViewMode.ALL
                ? "No lectures scheduled yet. Choose Add lecture to create the first one."
                : "No lectures are scheduled in this view.";
    }

    @Override
    protected int[] columnWidths() {
        return new int[]{70, 105, 70, 70, 100, 180, 190};
    }

    @Override
    protected List<Object[]> loadRows() {
        List<Schedule> schedules = switch (viewMode) {
            case ALL -> context.service().schedules();
            case DAILY -> context.service().onDate(viewStartDate);
            case WEEKLY -> context.service().between(viewStartDate, viewStartDate.plusDays(6));
        };
        List<Schedule> ordered = switch (sortOrder) {
            case DATE_AND_TIME -> ScheduleSorter.natural(schedules);
            case COURSE -> ScheduleSorter.byCourse(schedules);
            case LECTURER -> ScheduleSorter.byLecturer(schedules);
            case VENUE -> ScheduleSorter.byVenue(schedules);
        };
        List<Object[]> rows = new ArrayList<>();
        for (Schedule schedule : ordered) {
            rows.add(new Object[]{schedule.getId(), schedule.getDate(), schedule.getStartTime(), schedule.getEndTime(),
                    schedule.getCourse().getCode(), schedule.getLecturer().getName(), schedule.getVenue().getName()});
        }
        return rows;
    }

    // ------------------------------------------------------------- view controls

    private void addViewControls() {
        JLabel sortLabel = new JLabel("Sort by");
        sortLabel.setFont(Theme.font(Font.BOLD, 13));
        sortLabel.setForeground(Theme.TEXT_PRIMARY);
        JComboBox<SortOrder> sortChoice = new JComboBox<>(SortOrder.values());
        sortChoice.setFont(Theme.font(Font.PLAIN, 13));
        sortChoice.addActionListener(event -> {
            sortOrder = (SortOrder) sortChoice.getSelectedItem();
            refresh();
            context.announce("Sorted by " + sortOrder.toString().toLowerCase() + ".");
        });

        ActionButton allButton = new ActionButton("All lectures", ActionButton.Style.SECONDARY);
        allButton.addActionListener(event -> changeView(ViewMode.ALL));
        ActionButton dailyButton = new ActionButton("Daily view", ActionButton.Style.SECONDARY);
        dailyButton.addActionListener(event -> askForViewDate(ViewMode.DAILY));
        ActionButton weeklyButton = new ActionButton("Weekly view", ActionButton.Style.SECONDARY);
        weeklyButton.addActionListener(event -> askForViewDate(ViewMode.WEEKLY));

        viewDescription.setFont(Theme.font(Font.PLAIN, 13));
        viewDescription.setForeground(Theme.TEXT_MUTED);

        addExtraControl(sortLabel);
        addExtraControl(sortChoice);
        addExtraControl(allButton);
        addExtraControl(dailyButton);
        addExtraControl(weeklyButton);
        addExtraControl(viewDescription);
    }

    private void askForViewDate(ViewMode mode) {
        boolean weekly = mode == ViewMode.WEEKLY;
        FormDialog form = new FormDialog(context.window(), weekly ? "Weekly view" : "Daily view",
                weekly ? "Shows seven days starting from the date you enter." : "Shows every lecture on the date you enter.");
        JTextField date = form.addTextField(weekly ? "Week start date (yyyy-mm-dd)" : "Date (yyyy-mm-dd)", LocalDate.now().toString());
        boolean applied = form.showDialog(() -> {
            LocalDate chosen = parseDate(date.getText());
            viewStartDate = chosen;
            viewMode = mode;
        });
        if (applied) {
            changeView(mode);
        }
    }

    private void changeView(ViewMode mode) {
        viewMode = mode;
        updateViewDescription();
        refresh();
        context.announce(viewDescription.getText() + ".");
    }

    private void updateViewDescription() {
        viewDescription.setText(switch (viewMode) {
            case ALL -> "Showing all lectures";
            case DAILY -> "Daily view for " + viewStartDate;
            case WEEKLY -> "Weekly view from " + viewStartDate + " to " + viewStartDate.plusDays(6);
        });
    }

    // ------------------------------------------------------------------- forms

    @Override
    protected void showAddForm() {
        if (!hasRequiredRecords()) {
            return;
        }
        FormDialog form = new FormDialog(context.window(), "Add lecture", "Collision checks run before the lecture is saved.");
        JTextField id = form.addTextField("Schedule ID", "");
        ScheduleFields fields = addScheduleFields(form, null);
        submit(form, "Lecture scheduled.", () -> context.service().addSchedule(fields.build(id.getText())));
    }

    @Override
    protected void showEditForm(String key) {
        if (!hasRequiredRecords()) {
            return;
        }
        Schedule existing = context.service().findSchedule(key);
        FormDialog form = new FormDialog(context.window(), "Edit lecture", "Collision checks run before the changes are saved.");
        form.addReadOnlyField("Schedule ID", existing.getId());
        ScheduleFields fields = addScheduleFields(form, existing);
        submit(form, "Lecture updated.", () -> context.service().updateSchedule(key, fields.build(existing.getId())));
    }

    @Override
    protected void deleteRecord(String key) {
        context.service().deleteSchedule(key);
    }

    private boolean hasRequiredRecords() {
        if (context.service().courses().isEmpty() || context.service().lecturers().isEmpty()
                || context.service().venues().isEmpty()) {
            showBlockedMessage("Cannot schedule a lecture", "Register courses, lecturers and venues first.");
            return false;
        }
        return true;
    }

    private ScheduleFields addScheduleFields(FormDialog form, Schedule existing) {
        List<Course> courses = context.service().courses();
        List<Lecturer> lecturers = context.service().lecturers();
        List<Venue> venues = context.service().venues();

        JComboBox<Course> course = form.addChoiceField("Course", courses, existing == null ? courses.get(0) : existing.getCourse());
        JComboBox<Lecturer> lecturer = form.addChoiceField("Lecturer", lecturers, preferredLecturer(existing, courses.get(0)));
        JComboBox<Venue> venue = form.addChoiceField("Venue", venues, existing == null ? venues.get(0) : existing.getVenue());

        // Picking a course automatically selects the lecturer assigned to it.
        course.addActionListener(event -> {
            Course chosen = (Course) course.getSelectedItem();
            if (chosen != null && chosen.getLecturer() != null) {
                lecturer.setSelectedItem(chosen.getLecturer());
            }
        });

        JTextField date = form.createInlineTextField(existing == null ? LocalDate.now().toString() : existing.getDate().toString());
        JTextField start = form.createInlineTextField(existing == null ? "09:00" : existing.getStartTime().toString());
        JTextField end = form.createInlineTextField(existing == null ? "11:00" : existing.getEndTime().toString());
        form.addInlineFields(new String[]{"Date (yyyy-mm-dd)", "Start (HH:mm)", "End (HH:mm)"},
                new JComponent[]{date, start, end});
        return new ScheduleFields(course, lecturer, venue, date, start, end);
    }

    private Lecturer preferredLecturer(Schedule existing, Course firstCourse) {
        if (existing != null) {
            return existing.getLecturer();
        }
        return firstCourse.getLecturer();
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException problem) {
            throw new IllegalArgumentException("Enter the date as yyyy-mm-dd, for example 2026-11-23.");
        }
    }

    private static LocalTime parseTime(String text, String label) {
        try {
            return LocalTime.parse(text.trim());
        } catch (DateTimeParseException problem) {
            throw new IllegalArgumentException("Enter the " + label + " as HH:mm, for example 09:30.");
        }
    }

    /** Groups the schedule form inputs and turns them into a Schedule object. */
    private record ScheduleFields(JComboBox<Course> course, JComboBox<Lecturer> lecturer, JComboBox<Venue> venue,
                                  JTextField date, JTextField start, JTextField end) {
        Schedule build(String id) {
            return new Schedule(id, (Course) course.getSelectedItem(), (Lecturer) lecturer.getSelectedItem(),
                    (Venue) venue.getSelectedItem(), parseDate(date.getText()),
                    parseTime(start.getText(), "start time"), parseTime(end.getText(), "end time"));
        }
    }
}
