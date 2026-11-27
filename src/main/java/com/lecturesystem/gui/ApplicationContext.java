package com.lecturesystem.gui;

import com.lecturesystem.services.TimetableService;

import java.awt.Window;

/** What each page needs from the main window, kept small so pages stay independent. */
interface ApplicationContext {

    TimetableService service();

    /** The window used as the parent for dialogs. */
    Window window();

    /** Shows a short message in the status bar. */
    void announce(String message);

    /** Must be called after any change so every page and the dashboard reload their data. */
    void dataChanged();

    /** Fills every section with example records. Existing records are kept. */
    void loadSampleData();

    /** Removes every record after asking for confirmation. */
    void clearAllData();
}
