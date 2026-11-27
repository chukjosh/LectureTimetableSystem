package com.lecturesystem.gui;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Rounded button drawn by the application so it looks identical on every operating system. */
final class ActionButton extends JButton {

    enum Style { PRIMARY, SECONDARY }

    private final Style style;
    private boolean hovered;

    ActionButton(String text, Style style) {
        super(text);
        this.style = style;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Theme.font(Font.BOLD, 13));
        setBorder(new EmptyBorder(8, 18, 8, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    @Override
    public Dimension getPreferredSize() {
        FontMetrics metrics = getFontMetrics(getFont());
        int width = metrics.stringWidth(getText()) + getInsets().left + getInsets().right;
        return new Dimension(width, Theme.CONTROL_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean enabled = isEnabled();
        Color fill;
        Color text;
        Color outline = null;
        if (style == Style.PRIMARY) {
            fill = !enabled ? Theme.BORDER : hovered ? Theme.SIDEBAR_BACKGROUND : Theme.ACCENT;
            text = enabled ? Theme.TEXT_ON_DARK : Theme.TEXT_MUTED;
        } else {
            fill = !enabled ? Theme.PAGE_BACKGROUND : hovered ? Theme.PAGE_BACKGROUND : Theme.CARD_BACKGROUND;
            text = enabled ? Theme.TEXT_PRIMARY : Theme.TEXT_MUTED;
            outline = Theme.BORDER;
        }

        int width = getWidth();
        int height = getHeight();
        g.setColor(fill);
        g.fillRoundRect(0, 0, width - 1, height - 1, Theme.CONTROL_RADIUS * 2, Theme.CONTROL_RADIUS * 2);
        if (outline != null) {
            g.setColor(outline);
            g.drawRoundRect(0, 0, width - 1, height - 1, Theme.CONTROL_RADIUS * 2, Theme.CONTROL_RADIUS * 2);
        }
        if (hasFocus() && enabled) {
            g.setColor(Theme.blend(Theme.ACCENT, Color.WHITE, 0.5));
            g.drawRoundRect(2, 2, width - 5, height - 5, Theme.CONTROL_RADIUS * 2 - 3, Theme.CONTROL_RADIUS * 2 - 3);
        }

        g.setFont(getFont());
        FontMetrics metrics = g.getFontMetrics();
        g.setColor(text);
        int textX = (width - metrics.stringWidth(getText())) / 2;
        int textY = (height - metrics.getHeight()) / 2 + metrics.getAscent();
        g.drawString(getText(), textX, textY);
        g.dispose();
    }
}
