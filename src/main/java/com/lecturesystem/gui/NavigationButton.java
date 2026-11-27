package com.lecturesystem.gui;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Sidebar button. Plain white with black text on the black sidebar, so the label is
 * always readable. The current page is shown in a darker grey with a black bar.
 */
final class NavigationButton extends JButton {

    private boolean currentPage;
    private boolean hovered;

    NavigationButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setHorizontalAlignment(LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(Theme.font(Font.PLAIN, 14));
        setAlignmentX(LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        setPreferredSize(new Dimension(160, 40));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {
                hovered = false;
                repaint();
            }
        });
    }

    void setCurrentPage(boolean currentPage) {
        this.currentPage = currentPage;
        setFont(Theme.font(currentPage ? Font.BOLD : Font.PLAIN, 14));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        Color fill = currentPage ? Theme.NAV_BUTTON_CURRENT : hovered ? Theme.NAV_BUTTON_HOVER : Theme.NAV_BUTTON;
        g.setColor(fill);
        g.fillRoundRect(0, 0, width, height, Theme.CONTROL_RADIUS * 2, Theme.CONTROL_RADIUS * 2);

        if (currentPage) {
            g.setColor(Theme.NAV_TEXT);
            g.fillRoundRect(0, 9, 5, height - 18, 5, 5);
        }

        g.setFont(getFont());
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(Theme.NAV_TEXT);
        int textY = (height - metrics.getHeight()) / 2 + metrics.getAscent();
        g.drawString(getText(), 20, textY);
        g.dispose();
    }
}
