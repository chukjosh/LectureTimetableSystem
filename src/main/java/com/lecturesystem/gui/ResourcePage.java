package com.lecturesystem.gui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.RowSorter;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Shared layout for the Lecturers, Courses, Venues and Schedules pages:
 * a title, a search box, a styled table, an empty state and an action toolbar.
 * Subclasses only describe their columns, their rows and their forms.
 */
abstract class ResourcePage extends JPanel {

    private static final String TABLE_CARD = "table";
    private static final String EMPTY_CARD = "empty";

    protected final ApplicationContext context;
    protected final JTable table;

    private final String singularName;
    private final String pluralName;
    private final DefaultTableModel tableModel;
    private final TableRowSorter<DefaultTableModel> rowSorter;
    private final JTextField searchField;
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentArea = new JPanel(contentLayout);
    private final JLabel emptyStateLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel recordCountLabel = new JLabel();
    private final JPanel extraControls = new JPanel(new WrapLayout(10, 8));
    private final JPanel toolbar = new JPanel(new WrapLayout(10, 8));
    private final ActionButton editButton;
    private final ActionButton deleteButton;

    protected ResourcePage(ApplicationContext context, String title, String subtitle,
                           String singularName, String pluralName, String[] columnNames) {
        this.context = context;
        this.singularName = singularName;
        this.pluralName = pluralName;

        setLayout(new BorderLayout(0, 16));
        setBackground(Theme.PAGE_BACKGROUND);
        setBorder(new EmptyBorder(Theme.PAGE_PADDING, Theme.PAGE_PADDING, Theme.PAGE_PADDING, Theme.PAGE_PADDING));

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                // Lets the sorter order numbers and dates correctly instead of comparing text.
                if (getRowCount() > 0 && getValueAt(0, column) != null) {
                    return getValueAt(0, column).getClass();
                }
                return Object.class;
            }
        };
        table = new JTable(tableModel);
        rowSorter = new TableRowSorter<>(tableModel);
        searchField = createSearchField();

        configureTable();
        add(createTopArea(title, subtitle), BorderLayout.NORTH);
        add(createContentCard(), BorderLayout.CENTER);

        editButton = new ActionButton("Edit selected", ActionButton.Style.SECONDARY);
        deleteButton = new ActionButton("Delete selected", ActionButton.Style.SECONDARY);
        add(createBottomArea(), BorderLayout.SOUTH);
        updateButtonStates();

        // Wrapping toolbars need to recalculate their height whenever the window width changes.
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                extraControls.revalidate();
                toolbar.revalidate();
            }
        });
    }

    // ------------------------------------------------------------------ hooks

    /** Returns one array per table row. The first value must be the record's key. */
    protected abstract List<Object[]> loadRows();

    protected abstract void showAddForm();

    protected abstract void showEditForm(String key);

    protected abstract void deleteRecord(String key);

    /** Text shown when there is nothing to display and no search is active. */
    protected String emptyStateMessage() {
        return "No " + pluralName + " yet. Choose Add " + singularName + " to create the first one.";
    }

    /** Relative column widths so long text (names, venues) gets more room than IDs and times. */
    protected int[] columnWidths() {
        return null;
    }

    /** Pages that control their own ordering can turn off sorting by clicking column headers. */
    protected boolean headerSortingEnabled() {
        return true;
    }

    // --------------------------------------------------------------- helpers

    protected final void addToolbarButton(ActionButton button) {
        toolbar.add(button);
    }

    protected final void addExtraControl(JComponent component) {
        extraControls.add(component);
        extraControls.setVisible(true);
    }

    /** Runs a form and, when it was saved, refreshes everything and reports the result. */
    protected final void submit(FormDialog form, String successMessage, FormDialog.SaveAction action) {
        if (form.showDialog(action)) {
            context.announce(successMessage);
            context.dataChanged();
        }
    }

    protected final void showBlockedMessage(String title, String message) {
        UserMessages.showError(context.window(), title, message);
    }

    public final void refresh() {
        String selectedKey = selectedKey();
        tableModel.setRowCount(0);
        for (Object[] row : loadRows()) {
            tableModel.addRow(row);
        }
        restoreSelection(selectedKey);
        updateVisibleState();
    }

    // ------------------------------------------------------------ construction

    private JPanel createTopArea(String title, String subtitle) {
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 26));
        titleLabel.setForeground(Theme.TEXT_PRIMARY);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 14));
        subtitleLabel.setForeground(Theme.TEXT_MUTED);
        titles.add(titleLabel);
        titles.add(subtitleLabel);
        header.add(titles, BorderLayout.CENTER);

        JPanel searchHolder = new JPanel(new java.awt.GridBagLayout());
        searchHolder.setOpaque(false);
        searchField.setPreferredSize(new Dimension(190, Theme.CONTROL_HEIGHT));
        searchHolder.add(searchField);
        header.add(searchHolder, BorderLayout.EAST);
        top.add(header, BorderLayout.NORTH);

        extraControls.setOpaque(false);
        extraControls.setVisible(false);
        top.add(extraControls, BorderLayout.CENTER);
        return top;
    }

    private JPanel createContentCard() {
        contentArea.setBackground(Theme.CARD_BACKGROUND);
        contentArea.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Theme.CARD_BACKGROUND);
        contentArea.add(scrollPane, TABLE_CARD);

        emptyStateLabel.setFont(Theme.font(Font.PLAIN, 15));
        emptyStateLabel.setForeground(Theme.TEXT_MUTED);
        JPanel emptyState = new JPanel(new BorderLayout());
        emptyState.setBackground(Theme.CARD_BACKGROUND);
        emptyState.add(emptyStateLabel, BorderLayout.CENTER);
        contentArea.add(emptyState, EMPTY_CARD);
        return contentArea;
    }

    private JPanel createBottomArea() {
        JPanel bottom = new JPanel(new BorderLayout(16, 0));
        bottom.setOpaque(false);

        ActionButton addButton = new ActionButton("Add " + singularName, ActionButton.Style.PRIMARY);
        addButton.addActionListener(event -> showAddForm());
        editButton.addActionListener(event -> editSelected());
        deleteButton.addActionListener(event -> deleteSelected());
        toolbar.setOpaque(false);
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        bottom.add(toolbar, BorderLayout.CENTER);

        recordCountLabel.setFont(Theme.font(Font.PLAIN, 13));
        recordCountLabel.setForeground(Theme.TEXT_MUTED);
        recordCountLabel.setVerticalAlignment(SwingConstants.TOP);
        recordCountLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        bottom.add(recordCountLabel, BorderLayout.EAST);
        return bottom;
    }

    private JTextField createSearchField() {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                if (getText().isEmpty()) {
                    graphics.setFont(getFont());
                    graphics.setColor(Theme.TEXT_MUTED);
                    int baseline = (getHeight() - graphics.getFontMetrics().getHeight()) / 2 + graphics.getFontMetrics().getAscent();
                    graphics.drawString("Search " + pluralName, getInsets().left, baseline);
                }
            }
        };
        Theme.styleTextComponent(field);
        field.setToolTipText("Type to filter the table");
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applySearch();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applySearch();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applySearch();
            }
        });
        return field;
    }

    private void configureTable() {
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setFont(Theme.font(Font.PLAIN, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFocusable(true);
        table.setRowSorter(rowSorter);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        int[] widths = columnWidths();
        if (widths != null) {
            for (int column = 0; column < widths.length; column++) {
                table.getColumnModel().getColumn(column).setPreferredWidth(widths[column]);
            }
        }
        if (!headerSortingEnabled()) {
            for (int column = 0; column < tableModel.getColumnCount(); column++) {
                rowSorter.setSortable(column, false);
            }
        }

        TableCellRenderer bodyRenderer = new BodyCellRenderer();
        table.setDefaultRenderer(Object.class, bodyRenderer);
        table.setDefaultRenderer(Number.class, bodyRenderer);

        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderCellRenderer());
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));

        table.getSelectionModel().addListSelectionListener(event -> updateButtonStates());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && table.rowAtPoint(event.getPoint()) >= 0) {
                    editSelected();
                }
            }
        });
    }

    // ---------------------------------------------------------------- behaviour

    private void editSelected() {
        String key = selectedKey();
        if (key == null) {
            return;
        }
        try {
            showEditForm(key);
        } catch (RuntimeException problem) {
            UserMessages.showError(context.window(), "Operation failed", UserMessages.describe(problem));
        }
    }

    private void deleteSelected() {
        String key = selectedKey();
        if (key == null) {
            return;
        }
        if (!UserMessages.confirmDeletion(context.window(), singularName + " " + key)) {
            return;
        }
        try {
            deleteRecord(key);
            context.announce(capitalize(singularName) + " " + key + " deleted.");
            context.dataChanged();
        } catch (RuntimeException problem) {
            UserMessages.showError(context.window(), "Cannot delete " + singularName, UserMessages.describe(problem));
        }
    }

    private void applySearch() {
        String text = searchField.getText().trim();
        rowSorter.setRowFilter(text.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        updateVisibleState();
    }

    private void updateVisibleState() {
        int total = tableModel.getRowCount();
        int shown = table.getRowCount();
        boolean searching = !searchField.getText().trim().isEmpty();
        if (shown == 0) {
            emptyStateLabel.setText(searching && total > 0 ? "No " + pluralName + " match your search." : emptyStateMessage());
            contentLayout.show(contentArea, EMPTY_CARD);
        } else {
            contentLayout.show(contentArea, TABLE_CARD);
        }
        String noun = shown == 1 ? singularName : pluralName;
        recordCountLabel.setText(searching && shown != total ? shown + " of " + total + " " + pluralName : shown + " " + noun);
        updateButtonStates();
    }

    private void updateButtonStates() {
        boolean hasSelection = table.getSelectedRow() >= 0;
        editButton.setEnabled(hasSelection);
        deleteButton.setEnabled(hasSelection);
    }

    private String selectedKey() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        return String.valueOf(tableModel.getValueAt(table.convertRowIndexToModel(viewRow), 0));
    }

    private void restoreSelection(String key) {
        if (key == null) {
            return;
        }
        for (int viewRow = 0; viewRow < table.getRowCount(); viewRow++) {
            Object value = tableModel.getValueAt(table.convertRowIndexToModel(viewRow), 0);
            if (key.equals(String.valueOf(value))) {
                table.setRowSelectionInterval(viewRow, viewRow);
                return;
            }
        }
    }

    private static String capitalize(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    // ---------------------------------------------------------------- renderers

    private static final class BodyCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setHorizontalAlignment(value instanceof Number ? SwingConstants.CENTER : SwingConstants.LEFT);
            setForeground(Theme.TEXT_PRIMARY);
            if (selected) {
                setBackground(Theme.ROW_SELECTION);
            } else {
                setBackground(row % 2 == 0 ? Theme.CARD_BACKGROUND : Theme.PAGE_BACKGROUND);
            }
            return this;
        }
    }

    private static final class HeaderCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            String text = String.valueOf(value);
            RowSorter<?> sorter = table.getRowSorter();
            if (sorter != null && !sorter.getSortKeys().isEmpty()
                    && sorter.getSortKeys().get(0).getColumn() == table.convertColumnIndexToModel(column)) {
                text += sorter.getSortKeys().get(0).getSortOrder() == javax.swing.SortOrder.ASCENDING ? "  \u25B2" : "  \u25BC";
            }
            setText(text);
            setOpaque(true);
            setBackground(Theme.ACCENT);
            setForeground(Theme.TEXT_ON_DARK);
            setFont(Theme.font(Font.BOLD, 13));
            setBorder(new EmptyBorder(0, 14, 0, 14));
            Class<?> columnClass = table.getModel().getColumnClass(table.convertColumnIndexToModel(column));
            setHorizontalAlignment(Number.class.isAssignableFrom(columnClass) ? SwingConstants.CENTER : SwingConstants.LEFT);
            return this;
        }
    }
}
