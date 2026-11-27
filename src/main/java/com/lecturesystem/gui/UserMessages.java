package com.lecturesystem.gui;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.time.format.DateTimeParseException;

/** Friendly error text and standard message dialogs. */
final class UserMessages {

    private UserMessages() {
    }

    static String describe(Throwable problem) {
        if (problem instanceof DateTimeParseException) {
            return "Enter dates as yyyy-mm-dd and times as HH:mm (24-hour clock).";
        }
        if (problem instanceof NumberFormatException) {
            return "Enter a valid whole number.";
        }
        String message = problem.getMessage();
        return message == null || message.isBlank() ? "Something went wrong. Please try again." : message;
    }

    static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    static boolean confirmDeletion(Component parent, String description) {
        Object[] options = {"Delete", "Cancel"};
        int choice = JOptionPane.showOptionDialog(parent,
                "Delete " + description + "?\nThis cannot be undone.",
                "Confirm deletion", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[1]);
        return choice == 0;
    }

    static boolean confirmClearAll(Component parent) {
        Object[] options = {"Clear everything", "Cancel"};
        int choice = JOptionPane.showOptionDialog(parent,
                "This removes every lecturer, course, venue and lecture.\nThis cannot be undone.",
                "Clear all data", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[1]);
        return choice == 0;
    }

    static void showInformation(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
