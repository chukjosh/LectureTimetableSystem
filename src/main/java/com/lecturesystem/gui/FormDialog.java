package com.lecturesystem.gui;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.text.ParseException;
import java.util.List;

/**
 * One consistent form used for every add and edit action. Validation problems are
 * shown inside the form so the person never loses what they typed.
 */
final class FormDialog extends JDialog {

    /** The work done when Save is pressed. Throw an exception to show a message in the form. */
    interface SaveAction {
        void save();
    }

    private final JPanel fieldsPanel = new JPanel(new GridBagLayout());
    private final JLabel errorLabel = new JLabel();
    private final JPanel errorHolder = new JPanel(new BorderLayout());
    private int nextRow;
    private boolean saved;
    private SaveAction saveAction;

    FormDialog(Window owner, String title, String subtitle) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD_BACKGROUND);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(22, 24, 12, 24));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 19));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 13));
        subtitleLabel.setForeground(Theme.TEXT_MUTED);
        header.add(titleLabel);
        header.add(subtitleLabel);
        root.add(header, BorderLayout.NORTH);

        fieldsPanel.setOpaque(false);
        errorLabel.setFont(Theme.font(Font.PLAIN, 13));
        errorLabel.setForeground(Theme.ERROR);
        errorHolder.setOpaque(false);
        errorHolder.setBorder(new EmptyBorder(8, 0, 0, 0));
        errorHolder.add(errorLabel, BorderLayout.CENTER);
        errorHolder.setVisible(false);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(0, 24, 18, 24));
        center.add(fieldsPanel, BorderLayout.NORTH);
        center.add(errorHolder, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        footer.setBackground(Theme.PAGE_BACKGROUND);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        ActionButton cancelButton = new ActionButton("Cancel", ActionButton.Style.SECONDARY);
        ActionButton saveButton = new ActionButton("Save", ActionButton.Style.PRIMARY);
        cancelButton.addActionListener(event -> dispose());
        saveButton.addActionListener(event -> attemptSave());
        footer.add(cancelButton);
        footer.add(saveButton);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(event -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    JTextField addTextField(String label, String initialValue) {
        JTextField field = new JTextField(initialValue == null ? "" : initialValue);
        Theme.styleTextComponent(field);
        addLabeledRow(label, field);
        return field;
    }

    JTextField addReadOnlyField(String label, String value) {
        JTextField field = addTextField(label, value);
        field.setEditable(false);
        field.setBackground(Theme.PAGE_BACKGROUND);
        return field;
    }

    JSpinner addNumberField(String label, int initialValue, int minimum, int maximum) {
        JSpinner spinner = createNumberSpinner(initialValue, minimum, maximum);
        addLabeledRow(label, spinner);
        return spinner;
    }

    <T> JComboBox<T> addChoiceField(String label, List<T> items, T selected) {
        JComboBox<T> comboBox = new JComboBox<>(new DefaultComboBoxModel<>(new java.util.Vector<>(items)));
        comboBox.setFont(Theme.font(Font.PLAIN, 14));
        comboBox.setPreferredSize(new Dimension(comboBox.getPreferredSize().width, Theme.CONTROL_HEIGHT));
        if (selected != null) {
            comboBox.setSelectedItem(selected);
        }
        addLabeledRow(label, comboBox);
        return comboBox;
    }

    JComboBox<String> addEditableChoiceField(String label, List<String> suggestions, String initialValue) {
        JComboBox<String> comboBox = addChoiceField(label, suggestions, null);
        comboBox.setEditable(true);
        comboBox.setSelectedItem(initialValue);
        return comboBox;
    }

    /** Places several short fields (for example date, start and end time) on one row. */
    void addInlineFields(String[] labels, JComponent[] components) {
        JPanel row = new JPanel(new GridLayout(2, labels.length, 12, 4));
        row.setOpaque(false);
        for (String label : labels) {
            row.add(createLabel(label));
        }
        for (JComponent component : components) {
            row.add(component);
        }
        addRow(row, new Insets(12, 0, 0, 0));
    }

    JSpinner createInlineNumberField(int initialValue, int minimum, int maximum) {
        return createNumberSpinner(initialValue, minimum, maximum);
    }

    JTextField createInlineTextField(String initialValue) {
        JTextField field = new JTextField(initialValue);
        Theme.styleTextComponent(field);
        return field;
    }

    static int readNumber(JSpinner spinner) {
        try {
            spinner.commitEdit();
        } catch (ParseException problem) {
            throw new IllegalArgumentException("Enter a valid whole number.");
        }
        return ((Number) spinner.getValue()).intValue();
    }

    static String readEditableChoice(JComboBox<String> comboBox) {
        Object value = comboBox.getEditor().getItem();
        return value == null ? "" : value.toString();
    }

    /** Opens the form and returns true when the information was saved successfully. */
    boolean showDialog(SaveAction action) {
        this.saveAction = action;
        pack();
        setMinimumSize(new Dimension(440, getHeight()));
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return saved;
    }

    private void attemptSave() {
        showError(null);
        try {
            saveAction.save();
            saved = true;
            dispose();
        } catch (RuntimeException problem) {
            showError(UserMessages.describe(problem));
        }
    }

    private void showError(String message) {
        if (message == null || message.isBlank()) {
            errorHolder.setVisible(false);
            errorLabel.setText("");
        } else {
            String safeText = message.replace("&", "&amp;").replace("<", "&lt;").replace("\n", "<br>");
            errorLabel.setText("<html><div style='width:360px'>" + safeText + "</div></html>");
            errorHolder.setVisible(true);
        }
        pack();
    }

    static JSpinner createNumberSpinner(int initialValue, int minimum, int maximum) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(initialValue, minimum, maximum, 1));
        spinner.setFont(Theme.font(Font.PLAIN, 14));
        spinner.setPreferredSize(new Dimension(spinner.getPreferredSize().width, Theme.CONTROL_HEIGHT));
        return spinner;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 12));
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    private void addLabeledRow(String label, JComponent input) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        row.add(createLabel(label), BorderLayout.NORTH);
        row.add(input, BorderLayout.CENTER);
        addRow(row, new Insets(12, 0, 0, 0));
    }

    private void addRow(JComponent row, Insets insets) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = nextRow++;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = insets;
        fieldsPanel.add(row, constraints);
    }
}
