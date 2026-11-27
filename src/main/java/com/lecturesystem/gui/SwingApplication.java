package com.lecturesystem.gui;

import com.lecturesystem.services.TimetableService;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import java.awt.Dimension;
import java.awt.Font;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;

/** Program entry point and main window. Run this class, or double-click the packaged .jar file. */
public class SwingApplication extends JFrame {

    public static void main(String[] arguments) {
        SwingUtilities.invokeLater(() -> {
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default look and feel is fine when the system one is unavailable.
            }
            applyDefaultFonts();

            Path dataFile = findDataFile();
            TimetableService service;
            try {
                service = new TimetableService(dataFile);
            } catch (IllegalStateException problem) {
                JOptionPane.showMessageDialog(null,
                        problem.getMessage() + "\n\nCheck or remove " + dataFile + " and start the application again.",
                        "Could not start", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new SwingApplication(service).setVisible(true);
        });
    }

    public SwingApplication(TimetableService service) {
        super("Lecture Timetable & Venue Conflict Resolver");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new MainPanel(service, this));
        setSize(1180, 740);
        setMinimumSize(new Dimension(820, 520));
        setLocationRelativeTo(null);
    }

    /**
     * When run from a .jar file the data is kept in a "data" folder next to the jar, so the
     * saved records are found no matter where the program is started from. Otherwise the
     * "data" folder in the current directory is used.
     */
    private static Path findDataFile() {
        try {
            Path location = Path.of(SwingApplication.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isRegularFile(location) && location.getParent() != null) {
                return location.getParent().resolve("data").resolve("timetable.ser");
            }
        } catch (URISyntaxException | RuntimeException ignored) {
            // Fall back to the working directory below.
        }
        return Path.of("data", "timetable.ser");
    }

    /** Gives every standard Swing component (dialogs, combo boxes and so on) the same font. */
    private static void applyDefaultFonts() {
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource existing) {
                int style = existing.isBold() ? Font.BOLD : Font.PLAIN;
                UIManager.put(key, new FontUIResource(Theme.font(style, 13)));
            }
        }
    }
}
