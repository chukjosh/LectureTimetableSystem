package com.lecturesystem.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.util.ArrayList;
import java.util.List;

/**
 * Left aligned flow layout that moves components to a new row when the container
 * becomes too narrow, so toolbars never get cut off on small windows.
 */
final class WrapLayout implements LayoutManager {

    private final int horizontalGap;
    private final int verticalGap;

    WrapLayout(int horizontalGap, int verticalGap) {
        this.horizontalGap = horizontalGap;
        this.verticalGap = verticalGap;
    }

    @Override
    public void addLayoutComponent(String name, Component component) {
    }

    @Override
    public void removeLayoutComponent(Component component) {
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        return measure(parent, availableWidth(parent));
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        Dimension size = measure(parent, 1);
        return new Dimension(0, size.height);
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets insets = parent.getInsets();
        int maximumWidth = parent.getWidth() - insets.left - insets.right;
        int x = insets.left;
        int y = insets.top;
        int rowHeight = 0;
        List<Component> currentRow = new ArrayList<>();
        for (Component component : parent.getComponents()) {
            if (!component.isVisible()) {
                continue;
            }
            Dimension size = component.getPreferredSize();
            if (!currentRow.isEmpty() && x - insets.left + size.width > maximumWidth) {
                placeRow(currentRow, insets.left, y, rowHeight);
                currentRow.clear();
                x = insets.left;
                y += rowHeight + verticalGap;
                rowHeight = 0;
            }
            currentRow.add(component);
            x += size.width + horizontalGap;
            rowHeight = Math.max(rowHeight, size.height);
        }
        placeRow(currentRow, insets.left, y, rowHeight);
    }

    /** Places one row left to right, centring each component vertically within the row. */
    private void placeRow(List<Component> row, int startX, int top, int rowHeight) {
        int x = startX;
        for (Component component : row) {
            Dimension size = component.getPreferredSize();
            component.setBounds(x, top + (rowHeight - size.height) / 2, size.width, size.height);
            x += size.width + horizontalGap;
        }
    }

    private int availableWidth(Container parent) {
        Container container = parent;
        while (container.getWidth() == 0 && container.getParent() != null) {
            container = container.getParent();
        }
        Insets insets = parent.getInsets();
        int width = container.getWidth() - insets.left - insets.right;
        return width <= 0 ? Integer.MAX_VALUE / 2 : width;
    }

    private Dimension measure(Container parent, int maximumWidth) {
        Insets insets = parent.getInsets();
        int widest = 0;
        int rowWidth = 0;
        int rowHeight = 0;
        int totalHeight = 0;
        boolean firstRow = true;
        for (Component component : parent.getComponents()) {
            if (!component.isVisible()) {
                continue;
            }
            Dimension size = component.getPreferredSize();
            if (rowWidth > 0 && rowWidth + size.width > maximumWidth) {
                totalHeight += (firstRow ? 0 : verticalGap) + rowHeight;
                firstRow = false;
                widest = Math.max(widest, rowWidth - horizontalGap);
                rowWidth = 0;
                rowHeight = 0;
            }
            rowWidth += size.width + horizontalGap;
            rowHeight = Math.max(rowHeight, size.height);
        }
        if (rowWidth > 0) {
            totalHeight += (firstRow ? 0 : verticalGap) + rowHeight;
            widest = Math.max(widest, rowWidth - horizontalGap);
        }
        return new Dimension(widest + insets.left + insets.right, totalHeight + insets.top + insets.bottom);
    }
}
