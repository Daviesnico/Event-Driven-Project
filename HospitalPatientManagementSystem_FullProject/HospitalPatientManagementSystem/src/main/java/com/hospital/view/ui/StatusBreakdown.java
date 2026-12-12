package com.hospital.view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

/** One labelled row per appointment status: name, count, share, and a thin proportion bar. */
public class StatusBreakdown extends JPanel {

    public StatusBreakdown() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void setData(Map<String, Integer> counts) {
        removeAll();
        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        boolean first = true;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            if (!first) add(Box.createVerticalStrut(12));
            add(new Row(e.getKey(), e.getValue(), total));
            first = false;
        }
        revalidate();
        repaint();
    }

    private static final class Row extends JComponent {
        private final String status;
        private final int count;
        private final int total;

        Row(String status, int count, int total) {
            this.status = status;
            this.count = count;
            this.total = total;
            setAlignmentX(LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(200, 34));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            int pct = total == 0 ? 0 : Math.round(100f * count / total);
            setToolTipText(Theme.statusLabel(status) + ": " + count + " (" + pct + "%)");
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            Color color = Theme.statusColor(status);
            g2.setColor(color);
            g2.fill(new Ellipse2D.Float(0, 5, 9, 9));
            g2.setFont(Theme.font(Font.PLAIN, 13));
            g2.setColor(Theme.text());
            g2.drawString(Theme.statusLabel(status), 16, 14);
            int pct = total == 0 ? 0 : Math.round(100f * count / total);
            String right = count + "  ·  " + pct + "%";
            g2.setFont(Theme.font(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(right, getWidth() - fm.stringWidth(right), 14);
            float barY = 24, barH = 6, w = getWidth();
            g2.setColor(Theme.subtle());
            g2.fill(new RoundRectangle2D.Float(0, barY, w, barH, barH, barH));
            float fill = total == 0 ? 0 : w * count / total;
            if (fill > 0) {
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Float(0, barY, Math.max(barH, fill), barH, barH, barH));
            }
            g2.dispose();
        }
    }
}
