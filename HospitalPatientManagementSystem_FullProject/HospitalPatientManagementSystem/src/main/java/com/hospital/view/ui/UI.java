package com.hospital.view.ui;

import com.hospital.util.Errors;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Factory methods for consistently styled components, plus background-task helpers. */
public final class UI {
    private UI() { }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 22));
        l.setForeground(Theme.text());
        return l;
    }

    public static JLabel h2(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 15));
        l.setForeground(Theme.text());
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.PLAIN, 12.5f));
        l.setForeground(Theme.muted());
        return l;
    }

    public static JLabel text(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Theme.text());
        return l;
    }

    public static JButton primary(String text, String icon) {
        JButton b = new JButton(text, icon == null ? null : Icons.get(icon, 16, Color.WHITE));
        b.putClientProperty("FlatLaf.style", "background:#2370CD; foreground:#FFFFFF; hoverBackground:#1B64BE;"
                + " pressedBackground:#1757AC; borderWidth:0; focusWidth:0; innerFocusWidth:0; arc:10; font:bold;"
                + " disabledBackground:#9DC8F7; disabledText:#FFFFFF");
        return finish(b);
    }

    public static JButton secondary(String text, String icon) {
        JButton b = new JButton(text, icon == null ? null : Icons.get(icon, 16, Theme.text()));
        b.putClientProperty("FlatLaf.style", "arc:10; focusWidth:0; innerFocusWidth:0");
        return finish(b);
    }

    public static JButton danger(String text, String icon) {
        JButton b = new JButton(text, icon == null ? null : Icons.get(icon, 16, Theme.CRITICAL));
        b.setForeground(Theme.CRITICAL);
        b.putClientProperty("FlatLaf.style", "arc:10; focusWidth:0; innerFocusWidth:0");
        return finish(b);
    }

    public static JButton icon(String icon, String tooltip, Color color) {
        JButton b = new JButton(Icons.get(icon, 18, color));
        b.setToolTipText(tooltip);
        b.putClientProperty("JButton.buttonType", "borderless");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusable(false);
        return b;
    }

    private static JButton finish(JButton b) {
        b.setIconTextGap(8);
        b.setMargin(new Insets(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField search(String placeholder) {
        JTextField f = new JTextField(22);
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.putClientProperty("JTextField.leadingIcon", Icons.get("search", 16, Theme.muted()));
        f.putClientProperty("JTextField.showClearButton", true);
        f.putClientProperty("FlatLaf.style", "margin:6,8,6,8");
        return f;
    }

    public static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        if (placeholder != null) f.putClientProperty("JTextField.placeholderText", placeholder);
        f.putClientProperty("FlatLaf.style", "margin:6,8,6,8");
        return f;
    }

    public static JTextArea area(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setMargin(new Insets(6, 8, 6, 8));
        return a;
    }

    /** A transparent horizontal row of components. */
    public static JPanel row(int gap, Component... components) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        // FlowLayout also puts the gap before the first and after the last item; cancel that out.
        p.setBorder(BorderFactory.createEmptyBorder(0, -gap, 0, -gap));
        for (Component c : components) p.add(c);
        return p;
    }

    public static JPanel transparent(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JScrollPane scroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.card());
        sp.setOpaque(false);
        return sp;
    }

    /**
     * Wraps a page body so it fills the available space, and scrolls vertically only when the
     * window is too short to show it at its preferred height.
     */
    public static JScrollPane fitScroll(JComponent body) {
        JPanel holder = new FitPanel();
        holder.add(body, BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(holder, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private static final class FitPanel extends JPanel implements Scrollable {
        FitPanel() {
            super(new BorderLayout());
            setOpaque(false);
        }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 120; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport v && v.getHeight() >= getPreferredSize().height;
        }
    }

    /** Runs {@code work} off the event thread and passes its result to {@code onDone} on it. */
    public static <T> void async(Component owner, Callable<T> work, Consumer<T> onDone) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return work.call(); }

            @Override protected void done() {
                try {
                    onDone.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    error(owner, ex.getCause());
                }
            }
        }.execute();
    }

    public static void error(Component owner, Throwable ex) {
        Errors.unwrap(ex).printStackTrace();
        JOptionPane.showMessageDialog(owner, Errors.friendly(ex), "Something went wrong", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component owner, String title, String message) {
        return JOptionPane.showConfirmDialog(owner, message, title, JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
