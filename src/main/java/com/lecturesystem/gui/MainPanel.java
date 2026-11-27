package com.lecturesystem.gui;

import com.lecturesystem.services.SampleData;
import com.lecturesystem.services.TimetableService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Everything inside the window: the black sidebar on the left, the active page in the
 * centre and a status bar at the bottom. It is a plain panel so it can be placed in any
 * window and drawn without opening one.
 */
final class MainPanel extends JPanel implements ApplicationContext {

    private static final int WIDE_SIDEBAR_WIDTH = 220;
    private static final int NARROW_SIDEBAR_WIDTH = 176;
    private static final int NARROW_WINDOW_WIDTH = 900;

    private static final String DASHBOARD = "dashboard";
    private static final String LECTURERS = "lecturers";
    private static final String COURSES = "courses";
    private static final String VENUES = "venues";
    private static final String SCHEDULES = "schedules";

    private final TimetableService service;
    private final Window parentWindow;
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageArea = new JPanel(pageLayout);
    private final JLabel statusLabel = new JLabel("Ready");
    private final JPanel sidebar = new JPanel();
    private final Map<String, NavigationButton> navigationButtons = new LinkedHashMap<>();

    private final DashboardPage dashboardPage;
    private final LecturerPage lecturerPage;
    private final CoursePage coursePage;
    private final VenuePage venuePage;
    private final SchedulePage schedulePage;

    /** @param parentWindow the window that owns this panel, used as the parent of dialogs (may be null) */
    MainPanel(TimetableService service, Window parentWindow) {
        this.service = service;
        this.parentWindow = parentWindow;
        dashboardPage = new DashboardPage(this);
        lecturerPage = new LecturerPage(this);
        coursePage = new CoursePage(this);
        venuePage = new VenuePage(this);
        schedulePage = new SchedulePage(this);

        setLayout(new BorderLayout());
        buildSidebar();
        buildPages();
        add(createStatusBar(), BorderLayout.SOUTH);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                adaptSidebarToWidth();
            }
        });
        showPage(DASHBOARD);
    }

    void showPage(String pageKey) {
        refreshAllPages();
        pageLayout.show(pageArea, pageKey);
        navigationButtons.forEach((key, button) -> button.setCurrentPage(key.equals(pageKey)));
    }

    static String timetablePageKey() {
        return SCHEDULES;
    }

    // ------------------------------------------------------- ApplicationContext

    @Override
    public TimetableService service() {
        return service;
    }

    @Override
    public Window window() {
        return parentWindow;
    }

    @Override
    public void announce(String message) {
        statusLabel.setText(message);
    }

    @Override
    public void dataChanged() {
        refreshAllPages();
    }

    @Override
    public void loadSampleData() {
        try {
            SampleData.Summary summary = SampleData.load(service);
            dataChanged();
            announce("Sample data loaded.");
            UserMessages.showInformation(window(), "Sample data loaded", summary.describe()
                    + "\n\nUse Clear all data to remove everything, or edit and delete records one at a time.");
        } catch (RuntimeException problem) {
            UserMessages.showError(window(), "Could not load sample data", UserMessages.describe(problem));
        }
    }

    @Override
    public void clearAllData() {
        if (!UserMessages.confirmClearAll(window())) {
            return;
        }
        try {
            service.clearAll();
            dataChanged();
            announce("All data cleared.");
        } catch (RuntimeException problem) {
            UserMessages.showError(window(), "Could not clear data", UserMessages.describe(problem));
        }
    }

    // ---------------------------------------------------------------- building

    private void buildSidebar() {
        sidebar.setBackground(Theme.NAV_BACKGROUND);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(0, 16, 16, 16));

        JLabel brand = new JLabel("<html><b>LECTURE<br>PLANNER</b></html>");
        brand.setForeground(Color.WHITE);
        brand.setFont(Theme.font(Font.BOLD, 22));
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setBorder(new EmptyBorder(22, 4, 20, 0));
        sidebar.add(brand);

        addNavigationButton("Dashboard", DASHBOARD);
        addNavigationButton("Lecturers", LECTURERS);
        addNavigationButton("Courses", COURSES);
        addNavigationButton("Venues", VENUES);
        addNavigationButton("Timetable & Conflicts", SCHEDULES);

        sidebar.add(Box.createVerticalGlue());

        JLabel sampleHeading = new JLabel("SAMPLE DATA");
        sampleHeading.setForeground(Theme.NAV_MUTED_TEXT);
        sampleHeading.setFont(Theme.font(Font.BOLD, 11));
        sampleHeading.setAlignmentX(LEFT_ALIGNMENT);
        sampleHeading.setBorder(new EmptyBorder(8, 4, 8, 0));
        sidebar.add(sampleHeading);

        NavigationButton loadButton = new NavigationButton("Load sample data");
        loadButton.addActionListener(event -> loadSampleData());
        sidebar.add(loadButton);
        sidebar.add(Box.createVerticalStrut(6));
        NavigationButton clearButton = new NavigationButton("Clear all data");
        clearButton.addActionListener(event -> clearAllData());
        sidebar.add(clearButton);

        sidebar.setPreferredSize(new Dimension(WIDE_SIDEBAR_WIDTH, 0));
        add(sidebar, BorderLayout.WEST);
    }

    private void addNavigationButton(String text, String pageKey) {
        NavigationButton button = new NavigationButton(text);
        button.addActionListener(event -> showPage(pageKey));
        navigationButtons.put(pageKey, button);
        sidebar.add(button);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private void buildPages() {
        pageArea.setBackground(Theme.PAGE_BACKGROUND);
        pageArea.add(dashboardPage, DASHBOARD);
        pageArea.add(lecturerPage, LECTURERS);
        pageArea.add(coursePage, COURSES);
        pageArea.add(venuePage, VENUES);
        pageArea.add(schedulePage, SCHEDULES);
        add(pageArea, BorderLayout.CENTER);
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Theme.CARD_BACKGROUND);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                new EmptyBorder(8, 20, 8, 20)));
        statusLabel.setFont(Theme.font(Font.PLAIN, 13));
        statusLabel.setForeground(Theme.TEXT_MUTED);
        statusBar.add(statusLabel, BorderLayout.CENTER);
        return statusBar;
    }

    private void refreshAllPages() {
        dashboardPage.refresh();
        lecturerPage.refresh();
        coursePage.refresh();
        venuePage.refresh();
        schedulePage.refresh();
    }

    private void adaptSidebarToWidth() {
        int width = getWidth() < NARROW_WINDOW_WIDTH ? NARROW_SIDEBAR_WIDTH : WIDE_SIDEBAR_WIDTH;
        if (sidebar.getPreferredSize().width != width) {
            sidebar.setPreferredSize(new Dimension(width, 0));
            sidebar.revalidate();
        }
    }
}
