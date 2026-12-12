package com.hospital.view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Small line icons drawn with Java2D on a 24×24 grid, so they stay sharp at any scale. */
public final class Icons {
    private Icons() { }

    public static Icon get(String name, int size, Color color) {
        return new Painted(name, size, color);
    }

    /** A coloured circle with the person's initials. */
    public static Icon avatar(String name, int size) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                Color tint = Theme.tint(name);
                g2.setColor(Theme.alpha(tint, Theme.isDark() ? 70 : 38));
                g2.fill(new Ellipse2D.Double(x, y, size, size));
                g2.setColor(Theme.isDark() ? tint.brighter() : tint.darker());
                g2.setFont(Theme.font(Font.BOLD, size * 0.38f));
                String text = initials(name);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text, x + (size - fm.stringWidth(text)) / 2f, y + (size - fm.getHeight()) / 2f + fm.getAscent());
                g2.dispose();
            }
            public int getIconWidth() { return size; }
            public int getIconHeight() { return size; }
        };
    }

    public static String initials(String name) {
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.replace("Dr.", "").trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    private record Painted(String name, int size, Color color) implements Icon {
        public int getIconWidth() { return size; }
        public int getIconHeight() { return size; }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.scale(size / 24.0, size / 24.0);
            g2.setColor(color != null ? color : c != null ? c.getForeground() : Color.GRAY);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            draw(g2, name);
            g2.dispose();
        }
    }

    private static void draw(Graphics2D g, String name) {
        switch (name) {
            case "dashboard" -> {
                g.draw(rr(3.5, 3.5, 7, 7, 2)); g.draw(rr(13.5, 3.5, 7, 7, 2));
                g.draw(rr(3.5, 13.5, 7, 7, 2)); g.draw(rr(13.5, 13.5, 7, 7, 2));
            }
            case "patients" -> {
                g.draw(new Ellipse2D.Double(5.5, 4, 7, 7));
                g.draw(new Arc2D.Double(2.5, 14, 13, 12, 0, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(14.5, 5.5, 5, 5, -60, 300, Arc2D.OPEN));
                g.draw(new Arc2D.Double(15, 14.5, 7, 9, 0, 120, Arc2D.OPEN));
            }
            case "user" -> {
                g.draw(new Ellipse2D.Double(8, 3.5, 8, 8));
                g.draw(new Arc2D.Double(4, 14.5, 16, 13, 0, 180, Arc2D.OPEN));
            }
            case "doctors" -> {
                g.draw(rr(3.5, 3.5, 17, 17, 5));
                line(g, 12, 8, 12, 16); line(g, 8, 12, 16, 12);
            }
            case "calendar" -> {
                g.draw(rr(3.5, 5, 17, 15.5, 3));
                line(g, 3.5, 10, 20.5, 10); line(g, 8, 3, 8, 7); line(g, 16, 3, 16, 7);
            }
            case "clock" -> {
                g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                line(g, 12, 7.5, 12, 12); line(g, 12, 12, 15, 14);
            }
            case "records" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(14, 3.5); p.lineTo(6.5, 3.5); p.lineTo(6.5, 20.5); p.lineTo(17.5, 20.5); p.lineTo(17.5, 7); p.closePath();
                g.draw(p);
                line(g, 9.5, 12, 14.5, 12); line(g, 9.5, 16, 14.5, 16);
            }
            case "reports" -> {
                g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                line(g, 6, 20, 6, 13); line(g, 12, 20, 12, 5); line(g, 18, 20, 18, 10);
            }
            case "settings" -> {
                g.draw(new Ellipse2D.Double(9, 9, 6, 6));
                g.draw(new Ellipse2D.Double(5.5, 5.5, 13, 13));
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    line(g, 12 + 6.5 * Math.cos(a), 12 + 6.5 * Math.sin(a), 12 + 8.6 * Math.cos(a), 12 + 8.6 * Math.sin(a));
                }
            }
            case "logout" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(13, 4); p.lineTo(6, 4); p.lineTo(6, 20); p.lineTo(13, 20);
                g.draw(p);
                line(g, 10, 12, 20, 12); line(g, 16.5, 8.5, 20, 12); line(g, 16.5, 15.5, 20, 12);
            }
            case "plus" -> { line(g, 12, 5, 12, 19); line(g, 5, 12, 19, 12); }
            case "search" -> {
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                line(g, 14.6, 14.6, 20, 20);
            }
            case "edit" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(4, 20); p.lineTo(5, 15.5); p.lineTo(15.5, 5); p.lineTo(19, 8.5); p.lineTo(8.5, 19); p.closePath();
                g.draw(p);
                line(g, 13, 7.5, 16.5, 11);
            }
            case "trash" -> {
                line(g, 4, 7, 20, 7); line(g, 10, 4, 14, 4);
                Path2D p = new Path2D.Double();
                p.moveTo(6.5, 7); p.lineTo(7.5, 20); p.lineTo(16.5, 20); p.lineTo(17.5, 7);
                g.draw(p);
                line(g, 10.5, 11, 10.5, 16); line(g, 13.5, 11, 13.5, 16);
            }
            case "check" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(5, 12.5); p.lineTo(10, 17); p.lineTo(19, 7.5);
                g.draw(p);
            }
            case "x" -> { line(g, 6.5, 6.5, 17.5, 17.5); line(g, 17.5, 6.5, 6.5, 17.5); }
            case "download" -> {
                line(g, 12, 4, 12, 15); line(g, 7.5, 10.5, 12, 15); line(g, 16.5, 10.5, 12, 15); line(g, 5, 20, 19, 20);
            }
            case "print" -> {
                g.draw(rr(7, 3.5, 10, 5, 1)); g.draw(rr(3.5, 8.5, 17, 8.5, 2.5)); g.draw(rr(7, 13.5, 10, 7, 1));
            }
            case "lock" -> {
                g.draw(rr(5, 11, 14, 9.5, 2.5));
                g.draw(new Arc2D.Double(8, 4, 8, 12, 0, 180, Arc2D.OPEN));
                line(g, 8, 10, 8, 11); line(g, 16, 10, 16, 11);
            }
            case "database" -> {
                g.draw(new Ellipse2D.Double(5, 3.5, 14, 5));
                line(g, 5, 6, 5, 18); line(g, 19, 6, 19, 18);
                g.draw(new Arc2D.Double(5, 9.5, 14, 5, 180, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(5, 15.5, 14, 5, 180, 180, Arc2D.OPEN));
            }
            case "sun" -> {
                g.draw(new Ellipse2D.Double(8, 8, 8, 8));
                for (int i = 0; i < 8; i++) {
                    double a = Math.toRadians(i * 45);
                    line(g, 12 + 6.5 * Math.cos(a), 12 + 6.5 * Math.sin(a), 12 + 8.8 * Math.cos(a), 12 + 8.8 * Math.sin(a));
                }
            }
            case "moon" -> {
                Area a = new Area(new Ellipse2D.Double(4, 4, 16, 16));
                a.subtract(new Area(new Ellipse2D.Double(9.5, 1.5, 14, 14)));
                g.draw(a);
            }
            case "pulse" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 12); p.lineTo(7, 12); p.lineTo(10, 5.5); p.lineTo(14, 18.5); p.lineTo(17, 12); p.lineTo(21, 12);
                g.draw(p);
            }
            case "logo" -> {
                Area cross = new Area(rr(9, 3, 6, 18, 2));
                cross.add(new Area(rr(3, 9, 18, 6, 2)));
                g.fill(cross);
            }
            default -> g.draw(new Ellipse2D.Double(5, 5, 14, 14));
        }
    }

    private static RoundRectangle2D rr(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2);
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }
}
