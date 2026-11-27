package com.lecturesystem.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * Grid whose column count adapts to the available width: wide windows show all
 * cards in one row, narrow windows wrap them into two rows or a single column.
 */
final class ResponsiveGridLayout implements LayoutManager {

    private final int minimumCellWidth;
    private final int gap;

    ResponsiveGridLayout(int minimumCellWidth, int gap) {
        this.minimumCellWidth = minimumCellWidth;
        this.gap = gap;
    }

    @Override
    public void addLayoutComponent(String name, Component component) {
    }

    @Override
    public void removeLayoutComponent(Component component) {
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets insets = parent.getInsets();
        int width = Math.max(parent.getWidth() - insets.left - insets.right, minimumCellWidth);
        int count = parent.getComponentCount();
        int columns = columnsFor(width, count);
        int rows = count == 0 ? 0 : (count + columns - 1) / columns;
        int cellHeight = tallestCell(parent);
        int height = rows * cellHeight + Math.max(rows - 1, 0) * gap;
        return new Dimension(minimumCellWidth + insets.left + insets.right, height + insets.top + insets.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        return preferredLayoutSize(parent);
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets insets = parent.getInsets();
        int width = parent.getWidth() - insets.left - insets.right;
        int count = parent.getComponentCount();
        if (count == 0 || width <= 0) {
            return;
        }
        int columns = columnsFor(width, count);
        int cellWidth = (width - gap * (columns - 1)) / columns;
        int cellHeight = tallestCell(parent);
        for (int index = 0; index < count; index++) {
            int column = index % columns;
            int row = index / columns;
            parent.getComponent(index).setBounds(
                    insets.left + column * (cellWidth + gap),
                    insets.top + row * (cellHeight + gap),
                    cellWidth, cellHeight);
        }
    }

    private int columnsFor(int width, int count) {
        int fitting = Math.max(1, (width + gap) / (minimumCellWidth + gap));
        return Math.max(1, Math.min(count, fitting));
    }

    private int tallestCell(Container parent) {
        int tallest = 0;
        for (Component component : parent.getComponents()) {
            tallest = Math.max(tallest, component.getPreferredSize().height);
        }
        return tallest;
    }
}
