package com.hospital.view.ui;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Renders BOOKED / COMPLETED / CANCELLED as a soft pill with a coloured dot and a text label. */
public class StatusBadgeRenderer extends JComponent implements TableCellRenderer {
    private String status = "";
    private Color background;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
        status = value == null ? "" : value.toString();
        background = selected ? table.getSelectionBackground() : table.getBackground();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(background);
        g2.fillRect(0, 0, getWidth(), getHeight());
        String label = Theme.statusLabel(status);
        Color color = Theme.statusColor(status);
        g2.setFont(Theme.font(Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(label) + 30, h = 24;
        int x = 14, y = (getHeight() - h) / 2;
        g2.setColor(Theme.alpha(color, Theme.isDark() ? 55 : 28));
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, h, h));
        g2.setColor(color);
        g2.fill(new Ellipse2D.Float(x + 10, y + h / 2f - 3.5f, 7, 7));
        g2.setColor(Theme.text());
        g2.drawString(label, x + 22, y + (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
