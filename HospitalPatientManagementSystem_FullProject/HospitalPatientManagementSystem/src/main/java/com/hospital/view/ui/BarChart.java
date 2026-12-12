package com.hospital.view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

/**
 * A single-series vertical bar chart: thin bars with rounded tops anchored to the baseline,
 * recessive grid lines, a label on the tallest bar, and a tooltip for every bar on hover.
 */
public class BarChart extends JComponent {
    private String[] labels = new String[0];
    private String[] tooltips = new String[0];
    private int[] values = new int[0];
    private int hover = -1;
    private Rectangle[] hitAreas = new Rectangle[0];

    public BarChart() {
        setToolTipText("");
        setPreferredSize(new Dimension(400, 220));
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) { setHover(indexAt(e.getPoint())); }
            @Override public void mouseExited(MouseEvent e) { setHover(-1); }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setData(String[] labels, int[] values, String[] tooltips) {
        this.labels = labels;
        this.values = values;
        this.tooltips = tooltips;
        repaint();
    }

    private void setHover(int i) {
        if (i != hover) {
            hover = i;
            repaint();
        }
    }

    private int indexAt(Point p) {
        for (int i = 0; i < hitAreas.length; i++) {
            if (hitAreas[i] != null && hitAreas[i].contains(p)) return i;
        }
        return -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = indexAt(e.getPoint());
        return i >= 0 && i < tooltips.length ? tooltips[i] : null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int left = 30, right = 6, top = 22, bottom = 28;
        int w = getWidth() - left - right, h = getHeight() - top - bottom;
        int n = values.length;
        int max = 1;
        for (int v : values) max = Math.max(max, v);
        int step = Math.max(1, (int) Math.ceil(max / 4.0));
        int axisMax = step * 4;

        g2.setFont(Theme.font(Font.PLAIN, 11.5f));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i <= 4; i++) {
            int value = step * i;
            float y = top + h - (float) h * value / axisMax;
            g2.setColor(Theme.border());
            g2.draw(new Line2D.Float(left, y, left + w, y));
            g2.setColor(Theme.muted());
            String s = String.valueOf(value);
            g2.drawString(s, left - 8 - fm.stringWidth(s), y + fm.getAscent() / 2f - 1);
        }
        if (n == 0) {
            g2.dispose();
            return;
        }

        int maxIndex = 0;
        for (int i = 1; i < n; i++) if (values[i] > values[maxIndex]) maxIndex = i;
        float slot = (float) w / n;
        float barW = Math.min(34, slot * 0.5f);
        hitAreas = new Rectangle[n];
        for (int i = 0; i < n; i++) {
            float cx = left + slot * i + slot / 2;
            float barH = (float) h * values[i] / axisMax;
            float x = cx - barW / 2, y = top + h - barH;
            hitAreas[i] = new Rectangle((int) (left + slot * i), top, (int) slot, h + bottom);
            if (i == hover) {
                g2.setColor(Theme.subtle());
                g2.fillRoundRect((int) (cx - slot / 2 + 2), top - 6, (int) slot - 4, h + 6, 8, 8);
            }
            if (barH > 0) {
                g2.setColor(i == hover ? Theme.seriesHover() : Theme.series());
                g2.fill(topRounded(x, y, barW, barH, Math.min(4, barH)));
            }
            g2.setColor(i == hover ? Theme.text() : Theme.muted());
            String label = labels[i];
            g2.drawString(label, cx - fm.stringWidth(label) / 2f, top + h + 18);
            if ((i == maxIndex && values[i] > 0) || i == hover) {
                String v = String.valueOf(values[i]);
                g2.setFont(Theme.font(Font.BOLD, 12));
                FontMetrics bold = g2.getFontMetrics();
                g2.setColor(Theme.text());
                g2.drawString(v, cx - bold.stringWidth(v) / 2f, y - 6);
                g2.setFont(Theme.font(Font.PLAIN, 11.5f));
            }
        }
        g2.dispose();
    }

    private static Shape topRounded(float x, float y, float w, float h, float r) {
        Path2D p = new Path2D.Float();
        p.moveTo(x, y + h);
        p.lineTo(x, y + r);
        p.quadTo(x, y, x + r, y);
        p.lineTo(x + w - r, y);
        p.quadTo(x + w, y, x + w, y + r);
        p.lineTo(x + w, y + h);
        p.closePath();
        return p;
    }
}
