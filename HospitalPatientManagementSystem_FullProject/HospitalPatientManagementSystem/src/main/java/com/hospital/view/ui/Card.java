package com.hospital.view.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** A rounded surface with a hairline border, used to group content. */
public class Card extends JPanel {
    private JLabel subtitleLabel;

    public Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(18, 20, 18, 20));
    }

    public Card() {
        this(new BorderLayout(0, 14));
    }

    /** A card with a title row (title, optional subtitle, optional actions on the right) above its body. */
    public static Card titled(String title, String subtitle, JComponent body, JComponent... actions) {
        Card card = new Card();
        JPanel head = new JPanel(new BorderLayout(12, 0));
        head.setOpaque(false);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(UI.h2(title));
        if (subtitle != null) {
            text.add(Box.createVerticalStrut(2));
            card.subtitleLabel = UI.muted(subtitle);
            text.add(card.subtitleLabel);
        }
        head.add(text, BorderLayout.CENTER);
        if (actions.length > 0) head.add(UI.row(4, actions), BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    /** Updates the subtitle of a card made with {@link #titled}. */
    public void setSubtitle(String text) {
        if (subtitleLabel != null) subtitleLabel.setText(text);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 16, 16);
        g2.setColor(Theme.card());
        g2.fill(shape);
        g2.setColor(Theme.border());
        g2.draw(shape);
        g2.dispose();
    }
}
