package com.hospital.view;

import com.hospital.view.ui.Icons;
import com.hospital.view.ui.Theme;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/** The application logo: a white medical cross on a rounded blue square. */
final class AppIcon {
    private AppIcon() { }

    static Image image(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(0x338CED), size, size, Theme.ACCENT_PRESSED));
        g.fill(new RoundRectangle2D.Float(0, 0, size, size, size * 0.3f, size * 0.3f));
        int inner = Math.round(size * 0.56f);
        Icons.get("logo", inner, Color.WHITE).paintIcon(null, g, (size - inner) / 2, (size - inner) / 2);
        g.dispose();
        return img;
    }

    static List<Image> images() {
        return List.of(image(16), image(32), image(48), image(64));
    }
}
