package com.lecturesystem.gui;

import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Central place for every colour, font and spacing value used by the interface,
 * so all pages and components stay visually consistent.
 */
final class Theme {

    // Palette (unchanged from the original application).
    static final Color SIDEBAR_BACKGROUND = new Color(29, 46, 62);
    static final Color ACCENT = new Color(45, 62, 82);
    static final Color PAGE_BACKGROUND = new Color(245, 247, 250);
    static final Color CARD_BACKGROUND = Color.WHITE;
    static final Color BORDER = new Color(220, 225, 232);
    static final Color TEXT_PRIMARY = SIDEBAR_BACKGROUND;
    static final Color TEXT_MUTED = Color.GRAY;
    static final Color TEXT_ON_DARK = Color.WHITE;
    static final Color TEXT_ON_DARK_MUTED = Color.LIGHT_GRAY;

    // Plain black and white sidebar.
    static final Color NAV_BACKGROUND = Color.BLACK;
    static final Color NAV_BUTTON = Color.WHITE;
    static final Color NAV_BUTTON_HOVER = new Color(225, 225, 225);
    static final Color NAV_BUTTON_CURRENT = new Color(200, 200, 200);
    static final Color NAV_TEXT = Color.BLACK;
    static final Color NAV_MUTED_TEXT = new Color(170, 170, 170);

    // Derived from the palette above.
    static final Color ROW_SELECTION = blend(ACCENT, Color.WHITE, 0.82);

    // Only used to show validation problems inside forms.
    static final Color ERROR = new Color(176, 42, 48);

    static final int PAGE_PADDING = 24;
    static final int CARD_RADIUS = 12;
    static final int CONTROL_RADIUS = 8;
    static final int CONTROL_HEIGHT = 36;

    private static final String FONT_FAMILY = chooseFontFamily();

    private Theme() {
    }

    static Font font(int style, float size) {
        return new Font(FONT_FAMILY, style, 1).deriveFont(style, size);
    }

    static String fontFamily() {
        return FONT_FAMILY;
    }

    /** Mixes two colours; ratio 0 returns the first colour and 1 returns the second. */
    static Color blend(Color first, Color second, double ratio) {
        int red = (int) Math.round(first.getRed() * (1 - ratio) + second.getRed() * ratio);
        int green = (int) Math.round(first.getGreen() * (1 - ratio) + second.getGreen() * ratio);
        int blue = (int) Math.round(first.getBlue() * (1 - ratio) + second.getBlue() * ratio);
        return new Color(red, green, blue);
    }

    static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(18, 18, 18, 18));
    }

    static Border inputBorder(boolean focused) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(focused ? ACCENT : BORDER),
                new EmptyBorder(6, 10, 6, 10));
    }

    /** Applies the shared look to a text field so every input in the app matches. */
    static void styleTextComponent(JTextComponent field) {
        field.setFont(font(Font.PLAIN, 14));
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setBorder(inputBorder(false));
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) {
                field.setBorder(inputBorder(true));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                field.setBorder(inputBorder(false));
            }
        });
        Dimension size = field.getPreferredSize();
        field.setPreferredSize(new Dimension(size.width, Math.max(size.height, CONTROL_HEIGHT)));
    }

    private static String chooseFontFamily() {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String candidate : new String[]{"Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Roboto", "Noto Sans", "Ubuntu"}) {
            if (installed.contains(candidate)) {
                return candidate;
            }
        }
        return Font.SANS_SERIF;
    }
}
