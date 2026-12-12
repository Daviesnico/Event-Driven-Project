package com.hospital.view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** A short confirmation that appears at the bottom-right of the window and fades away by itself. */
public final class Toast {
    private static final String KEY = "hpms.toast";

    private Toast() { }

    public static void success(Component owner, String message) { show(owner, message, Theme.GOOD, "check"); }
    public static void info(Component owner, String message) { show(owner, message, Theme.series(), "check"); }

    private static void show(Component owner, String message, Color color, String icon) {
        JRootPane root = owner instanceof JRootPane r ? r : SwingUtilities.getRootPane(owner);
        if (root == null) return;
        JLayeredPane layers = root.getLayeredPane();
        Object old = root.getClientProperty(KEY);
        if (old instanceof Component c) layers.remove(c);

        JLabel label = new JLabel(message, Icons.get(icon, 18, color), SwingConstants.LEFT);
        label.setForeground(Color.WHITE);
        label.setFont(Theme.font(Font.BOLD, 13));
        label.setIconTextGap(10);
        JPanel toast = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 40));
                g2.fill(new RoundRectangle2D.Float(1, 3, getWidth() - 2, getHeight() - 3, 14, 14));
                g2.setColor(new Color(0x1F2937));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 3, 14, 14));
                g2.dispose();
            }
        };
        toast.setOpaque(false);
        toast.setBorder(BorderFactory.createEmptyBorder(12, 16, 15, 20));
        toast.add(label);
        Dimension size = toast.getPreferredSize();
        toast.setBounds(layers.getWidth() - size.width - 24, layers.getHeight() - size.height - 24, size.width, size.height);
        layers.add(toast, JLayeredPane.POPUP_LAYER);
        root.putClientProperty(KEY, toast);
        layers.repaint();

        Timer timer = new Timer(2800, e -> {
            layers.remove(toast);
            if (root.getClientProperty(KEY) == toast) root.putClientProperty(KEY, null);
            layers.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }
}
