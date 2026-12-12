package com.hospital.view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** A headline number with a label, an icon and a short note. */
public class StatCard extends Card {
    private final JLabel value = new JLabel("–");
    private final JLabel note = UI.muted(" ");

    public StatCard(String title, String icon, Color tint) {
        super(new BorderLayout(0, 4));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 16));
        JComponent badge = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.alpha(tint, Theme.isDark() ? 60 : 30));
                g2.fill(new RoundRectangle2D.Float(0, 0, 36, 36, 12, 12));
                Icons.get(icon, 20, tint).paintIcon(this, g2, 8, 8);
                g2.dispose();
            }
        };
        badge.setPreferredSize(new Dimension(36, 36));

        JLabel label = UI.muted(title);
        label.setFont(Theme.font(Font.PLAIN, 13));
        value.setFont(Theme.font(Font.BOLD, 26));
        value.setForeground(Theme.text());

        JPanel top = UI.transparent(new BorderLayout(8, 0));
        JPanel text = UI.transparent(new BorderLayout(0, 2));
        text.add(label, BorderLayout.NORTH);
        text.add(value, BorderLayout.CENTER);
        top.add(text, BorderLayout.CENTER);
        JPanel badgeWrap = UI.transparent(new BorderLayout());
        badgeWrap.add(badge, BorderLayout.NORTH);
        top.add(badgeWrap, BorderLayout.EAST);
        add(top, BorderLayout.CENTER);
        add(note, BorderLayout.SOUTH);
    }

    public void setValue(String text) { value.setText(text); }

    public void setNote(String text) {
        note.setText(text == null || text.isEmpty() ? " " : text);
        note.setToolTipText(text);
    }
}
