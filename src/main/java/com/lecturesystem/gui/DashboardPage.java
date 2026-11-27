package com.lecturesystem.gui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.function.IntSupplier;

/** Landing page: live totals for each record type and a short quick start guide. */
final class DashboardPage extends JPanel {

    private final JLabel lecturerTotal = new JLabel();
    private final JLabel courseTotal = new JLabel();
    private final JLabel venueTotal = new JLabel();
    private final JLabel scheduleTotal = new JLabel();
    private final ApplicationContext context;
    private final JPanel statGrid = new JPanel(new ResponsiveGridLayout(190, 16));

    DashboardPage(ApplicationContext context) {
        this.context = context;
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.PAGE_BACKGROUND);
        setBorder(new EmptyBorder(Theme.PAGE_PADDING, Theme.PAGE_PADDING, Theme.PAGE_PADDING, Theme.PAGE_PADDING));

        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        statGrid.setOpaque(false);
        statGrid.add(createStatCard("Lecturers", lecturerTotal));
        statGrid.add(createStatCard("Courses", courseTotal));
        statGrid.add(createStatCard("Venues", venueTotal));
        statGrid.add(createStatCard("Schedules", scheduleTotal));
        body.add(statGrid, BorderLayout.NORTH);
        JPanel quickStartHolder = new JPanel(new BorderLayout());
        quickStartHolder.setOpaque(false);
        quickStartHolder.add(createQuickStartCard(), BorderLayout.NORTH);
        body.add(quickStartHolder, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                statGrid.revalidate();
            }
        });
    }

    void refresh() {
        show(lecturerTotal, () -> context.service().lecturers().size());
        show(courseTotal, () -> context.service().courses().size());
        show(venueTotal, () -> context.service().venues().size());
        show(scheduleTotal, () -> context.service().schedules().size());
    }

    private static void show(JLabel label, IntSupplier total) {
        label.setText(String.valueOf(total.getAsInt()));
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard");
        title.setFont(Theme.font(Font.BOLD, 26));
        title.setForeground(Theme.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Manage academic resources and resolve timetable collisions.");
        subtitle.setFont(Theme.font(Font.PLAIN, 14));
        subtitle.setForeground(Theme.TEXT_MUTED);
        header.add(title);
        header.add(subtitle);
        return header;
    }

    private JPanel createStatCard(String title, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Theme.CARD_BACKGROUND);
        card.setBorder(Theme.cardBorder());
        value.setFont(Theme.font(Font.BOLD, 34));
        value.setForeground(Theme.TEXT_PRIMARY);
        JLabel caption = new JLabel(title);
        caption.setFont(Theme.font(Font.PLAIN, 14));
        caption.setForeground(Theme.TEXT_MUTED);
        card.add(value, BorderLayout.CENTER);
        card.add(caption, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createQuickStartCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Theme.CARD_BACKGROUND);
        card.setBorder(Theme.cardBorder());

        JLabel heading = new JLabel("Quick start");
        heading.setFont(Theme.font(Font.BOLD, 17));
        heading.setForeground(Theme.TEXT_PRIMARY);

        JTextArea steps = new JTextArea(
                "1. Register lecturers, courses and venues.\n"
                        + "2. Assign a lecturer to each course.\n"
                        + "3. Create schedules in Timetable and Conflicts.\n"
                        + "4. The shared service checks lecturer clashes, venue clashes and capacity.\n\n"
                        + "Want to look around first? Load the sample data, then clear it with one click.");
        steps.setEditable(false);
        steps.setFocusable(false);
        steps.setOpaque(false);
        steps.setLineWrap(true);
        steps.setWrapStyleWord(true);
        steps.setFont(Theme.font(Font.PLAIN, 15));
        steps.setForeground(Theme.TEXT_PRIMARY);

        ActionButton loadButton = new ActionButton("Load sample data", ActionButton.Style.PRIMARY);
        loadButton.addActionListener(event -> context.loadSampleData());
        ActionButton clearButton = new ActionButton("Clear all data", ActionButton.Style.SECONDARY);
        clearButton.addActionListener(event -> context.clearAllData());
        JPanel buttonRow = new JPanel(new WrapLayout(10, 8));
        buttonRow.setOpaque(false);
        buttonRow.add(loadButton);
        buttonRow.add(clearButton);

        card.add(heading, BorderLayout.NORTH);
        card.add(steps, BorderLayout.CENTER);
        card.add(buttonRow, BorderLayout.SOUTH);
        return card;
    }
}
