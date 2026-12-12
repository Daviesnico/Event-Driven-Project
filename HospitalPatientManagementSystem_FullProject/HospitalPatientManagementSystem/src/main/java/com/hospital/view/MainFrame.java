package com.hospital.view;

import com.hospital.util.AppPrefs;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.Session;
import com.hospital.view.pages.AppointmentsPage;
import com.hospital.view.pages.DashboardPage;
import com.hospital.view.pages.DoctorsPage;
import com.hospital.view.pages.Page;
import com.hospital.view.pages.PatientsPage;
import com.hospital.view.pages.RecordsPage;
import com.hospital.view.pages.ReportsPage;
import com.hospital.view.pages.SettingsPage;
import com.hospital.view.ui.Fmt;
import com.hospital.view.ui.Icons;
import com.hospital.view.ui.Theme;
import com.hospital.view.ui.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** The main window: a navigation sidebar, a page header, and the active page. */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final JLabel pageTitle = UI.title("");
    private final JLabel pageSubtitle = UI.muted("");

    public MainFrame(String startPage) {
        setTitle("Hospital Patient Management System");
        setIconImages(AppIcon.images());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1100, 660));
        setLocationRelativeTo(null);
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        if (screen.width < 1400 || screen.height < 880) setExtendedState(MAXIMIZED_BOTH);

        register("dashboard", "Dashboard", "dashboard", new DashboardPage(this::navigate));
        register("patients", "Patients", "patients", new PatientsPage());
        register("doctors", "Doctors", "doctors", new DoctorsPage());
        register("appointments", "Appointments", "calendar", new AppointmentsPage());
        if (Session.canViewRecords()) register("records", "Medical Records", "records", new RecordsPage());
        register("reports", "Reports", "reports", new ReportsPage());
        register("settings", "Settings", "settings", new SettingsPage(this::reloadTheme));

        JPanel main = new JPanel(new BorderLayout(0, 22));
        main.setBackground(Theme.bg());
        main.setBorder(new EmptyBorder(26, 30, 26, 30));
        main.add(header(), BorderLayout.NORTH);
        content.setOpaque(false);
        main.add(content, BorderLayout.CENTER);

        JPanel root = new JPanel(new BorderLayout());
        root.add(sidebar(), BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
        navigate(pages.containsKey(startPage) ? startPage : "dashboard");
    }

    private void register(String key, String label, String icon, Page page) {
        pages.put(key, page);
        content.add((Component) page, key);
        navButtons.put(key, new NavButton(label, icon));
        navButtons.get(key).addActionListener(e -> navigate(key));
    }

    public void navigate(String key) {
        Page page = pages.get(key);
        if (page == null) return;
        navButtons.forEach((k, b) -> b.setActive(k.equals(key)));
        pageTitle.setText(page.title());
        pageSubtitle.setText(page.subtitle());
        cards.show(content, key);
        page.refresh();
    }

    private JComponent header() {
        JPanel titles = UI.transparent(null);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(4));
        pageSubtitle.setFont(Theme.font(Font.PLAIN, 13.5f));
        titles.add(pageSubtitle);

        boolean embedded = DatabaseConnection.isEmbedded();
        Chip db = new Chip(embedded ? "Demo database" : "MySQL connected", embedded ? Theme.WARNING : Theme.GOOD);
        db.setToolTipText(embedded ? "MySQL isn't reachable, so data is kept in the built-in database. See Settings."
                : DatabaseConnection.url());
        JLabel date = UI.muted(Fmt.longDate(LocalDate.now()));
        date.setIcon(Icons.get("calendar", 16, Theme.muted()));
        date.setIconTextGap(8);
        date.setFont(Theme.font(Font.PLAIN, 13));

        JPanel right = UI.row(16, date, db);
        JPanel header = UI.transparent(new BorderLayout());
        header.add(titles, BorderLayout.WEST);
        JPanel rightWrap = UI.transparent(new GridBagLayout());
        rightWrap.add(right);
        header.add(rightWrap, BorderLayout.EAST);
        return header;
    }

    private JComponent sidebar() {
        JPanel side = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(Theme.sidebar());
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(248, 0));
        side.setBorder(new EmptyBorder(22, 16, 18, 16));

        JPanel brand = UI.transparent(new BorderLayout(12, 0));
        brand.add(new JLabel(new ImageIcon(AppIcon.image(40))), BorderLayout.WEST);
        JPanel brandText = UI.transparent(new GridLayout(2, 1));
        JLabel name = new JLabel("Hospital PMS");
        name.setFont(Theme.font(Font.BOLD, 16));
        name.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Patient Management");
        tagline.setFont(Theme.font(Font.PLAIN, 12));
        tagline.setForeground(Theme.sidebarText());
        brandText.add(name);
        brandText.add(tagline);
        brand.add(brandText, BorderLayout.CENTER);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        side.add(brand);
        side.add(Box.createVerticalStrut(30));

        JLabel menu = new JLabel("MENU");
        menu.setFont(Theme.font(Font.BOLD, 11));
        menu.setForeground(new Color(0x6B778C));
        menu.setBorder(new EmptyBorder(0, 14, 8, 0));
        menu.setAlignmentX(LEFT_ALIGNMENT);
        side.add(menu);
        for (NavButton b : navButtons.values()) {
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());
        side.add(userBlock());
        return side;
    }

    private JComponent userBlock() {
        JPanel block = new JPanel(new BorderLayout(10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.dispose();
            }
        };
        block.setOpaque(false);
        block.setBorder(new EmptyBorder(10, 12, 10, 6));
        block.setAlignmentX(LEFT_ALIGNMENT);
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        String username = Session.user() == null ? "guest" : Session.user().username();
        block.add(new JLabel(Icons.avatar(username, 36)), BorderLayout.WEST);
        JPanel text = UI.transparent(new GridLayout(2, 1));
        JLabel name = new JLabel(username);
        name.setFont(Theme.font(Font.BOLD, 13));
        name.setForeground(Color.WHITE);
        JLabel role = new JLabel(Session.user() == null ? "" : Session.user().roleLabel());
        role.setFont(Theme.font(Font.PLAIN, 12));
        role.setForeground(Theme.sidebarText());
        text.add(name);
        text.add(role);
        block.add(text, BorderLayout.CENTER);
        JButton logout = UI.icon("logout", "Sign out", Theme.sidebarText());
        logout.addActionListener(e -> logout());
        block.add(logout, BorderLayout.EAST);
        return block;
    }

    private void logout() {
        if (!UI.confirm(this, "Sign out", "Sign out of the Hospital Patient Management System?")) return;
        Session.logout();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void reloadTheme() {
        Theme.install(AppPrefs.darkTheme());
        dispose();
        MainFrame fresh = new MainFrame("settings");
        fresh.setBounds(getBounds());
        fresh.setExtendedState(getExtendedState());
        fresh.setVisible(true);
    }

    /** A sidebar navigation entry. */
    private static final class NavButton extends JButton {
        private final String iconName;
        private boolean active;

        NavButton(String text, String iconName) {
            super(text);
            this.iconName = iconName;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setHorizontalAlignment(LEFT);
            setIconTextGap(12);
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(216, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setActive(false);
        }

        void setActive(boolean active) {
            this.active = active;
            Color color = active ? Color.WHITE : Theme.sidebarText();
            setForeground(color);
            setIcon(Icons.get(iconName, 18, color));
            setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 13.5f));
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(Theme.ACCENT);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 16));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** A small rounded label with a coloured status dot. */
    private static final class Chip extends JLabel {
        private final Color dot;

        Chip(String text, Color dot) {
            super(text);
            this.dot = dot;
            setFont(Theme.font(Font.BOLD, 12));
            setForeground(Theme.text());
            setBorder(new EmptyBorder(6, 26, 6, 12));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.card());
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
            g2.setColor(Theme.border());
            g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight()));
            g2.setColor(dot);
            g2.fill(new Ellipse2D.Float(12, getHeight() / 2f - 4, 8, 8));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
