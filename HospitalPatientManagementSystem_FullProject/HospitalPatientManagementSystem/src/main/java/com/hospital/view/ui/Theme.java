package com.hospital.view.ui;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.themes.FlatMacLightLaf;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/** Colours, fonts and look-and-feel setup shared by every screen. */
public final class Theme {
    public static final Color ACCENT = new Color(0x2370CD);
    public static final Color ACCENT_HOVER = new Color(0x1B64BE);
    public static final Color ACCENT_PRESSED = new Color(0x1757AC);

    // Status colours: always shown together with a text label, never on their own.
    public static final Color GOOD = new Color(0x0AAC23);
    public static final Color WARNING = new Color(0xFBB315);
    public static final Color CRITICAL = new Color(0xDC3C3D);

    // Decorative tints for icons and avatars.
    public static final Color[] TINTS = {
            new Color(0x257DE0), new Color(0x00B894), new Color(0xF47230), new Color(0x6A4CE2),
            new Color(0xEE7FAC), new Color(0x008A17), new Color(0xF2A600), new Color(0xEC4647)};

    private Theme() { }

    public static void install(boolean dark) {
        FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#2370CD"));
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Table.rowHeight", 40);
        UIManager.put("Table.cellMargins", new Insets(0, 14, 0, 14));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("TableHeader.height", 38);
        UIManager.put("TableHeader.separatorColor", null);
        UIManager.put("Table.selectionBackground", dark ? new Color(0x23395B) : new Color(0xE4EEFB));
        UIManager.put("Table.selectionForeground", dark ? Color.WHITE : new Color(0x1A2230));
        UIManager.put("Table.selectionInactiveBackground", dark ? new Color(0x23395B) : new Color(0xE4EEFB));
        UIManager.put("Table.selectionInactiveForeground", dark ? Color.WHITE : new Color(0x1A2230));
        UIManager.put("TitlePane.unifiedBackground", true);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("PopupMenu.borderCornerRadius", 10);
        if (dark) FlatMacDarkLaf.setup();
        else FlatMacLightLaf.setup();
    }

    public static boolean isDark() { return FlatLaf.isLafDark(); }

    public static Color bg() { return isDark() ? new Color(0x16181C) : new Color(0xF4F6FA); }
    public static Color card() { return isDark() ? new Color(0x21242A) : Color.WHITE; }
    public static Color border() { return isDark() ? new Color(0x30343C) : new Color(0xE4E8EF); }
    public static Color text() { return isDark() ? new Color(0xE8EAED) : new Color(0x1A2230); }
    public static Color muted() { return isDark() ? new Color(0x9AA3AF) : new Color(0x667085); }
    public static Color subtle() { return isDark() ? new Color(0x2A2E35) : new Color(0xF1F4F8); }
    public static Color sidebar() { return isDark() ? new Color(0x101216) : new Color(0x0F1B2D); }
    public static Color sidebarText() { return new Color(0xA9B4C6); }

    /** The single series colour for charts, stepped for the current surface. */
    public static Color series() { return isDark() ? new Color(0x338CED) : new Color(0x257DE0); }
    public static Color seriesHover() { return isDark() ? new Color(0x6AABF1) : new Color(0x1B64BE); }

    public static Color statusColor(String status) {
        if (status == null) return muted();
        return switch (status) {
            case "COMPLETED" -> GOOD;
            case "CANCELLED" -> CRITICAL;
            default -> series();
        };
    }

    public static String statusLabel(String status) {
        if (status == null || status.isEmpty()) return "";
        return status.charAt(0) + status.substring(1).toLowerCase();
    }

    public static Color tint(String key) {
        return TINTS[Math.floorMod(key == null ? 0 : key.hashCode(), TINTS.length)];
    }

    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    public static Font font(int style, float size) {
        Font base = UIManager.getFont("defaultFont");
        if (base == null) base = new Font("Segoe UI", Font.PLAIN, 13);
        return base.deriveFont(style, size);
    }
}
