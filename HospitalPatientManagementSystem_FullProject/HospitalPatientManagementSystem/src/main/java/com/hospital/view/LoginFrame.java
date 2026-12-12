package com.hospital.view;

import com.hospital.dao.UserDAO;
import com.hospital.model.User;
import com.hospital.util.AppPrefs;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.DatabaseInitializer;
import com.hospital.util.Errors;
import com.hospital.util.Session;
import com.hospital.view.ui.Icons;
import com.hospital.view.ui.Theme;
import com.hospital.view.ui.UI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Arrays;
import java.util.Optional;

/** The sign-in window. It also prepares the database while the user types. */
public class LoginFrame extends JFrame {
    private final UserDAO users = new UserDAO();
    private final JTextField username = UI.field("Username");
    private final JPasswordField password = new JPasswordField();
    private final JButton signIn = UI.primary("Sign in", null);
    private final JLabel error = new JLabel(" ");
    private final JLabel status = UI.muted("Connecting to the database…");
    private final JLabel hint = UI.muted(" ");
    private boolean ready;

    public LoginFrame() {
        setTitle("Sign in · Hospital Patient Management System");
        setIconImages(AppIcon.images());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 640);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(brandPanel());
        root.add(formPanel());
        setContentPane(root);
        getRootPane().setDefaultButton(signIn);
        signIn.addActionListener(e -> signIn());
        connect();
    }

    private JComponent brandPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x1F64C0), getWidth(), getHeight(), new Color(0x0F1B2D)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fill(new Ellipse2D.Float(getWidth() - 260, -140, 420, 420));
                g2.fill(new Ellipse2D.Float(-120, getHeight() - 200, 320, 320));
                g2.dispose();
            }
        };
        panel.setBorder(new EmptyBorder(44, 48, 36, 48));

        JPanel brand = UI.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JLabel logo = new JLabel("Hospital PMS", new ImageIcon(AppIcon.image(40)), SwingConstants.LEFT);
        logo.setIconTextGap(12);
        logo.setFont(Theme.font(Font.BOLD, 17));
        logo.setForeground(Color.WHITE);
        brand.add(logo);

        JPanel middle = UI.transparent(null);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        JLabel headline = new JLabel("<html>Care, organised.</html>");
        headline.setFont(Theme.font(Font.BOLD, 34));
        headline.setForeground(Color.WHITE);
        JLabel lead = new JLabel("<html>Patients, doctors, appointments and<br>medical records in one place.</html>");
        lead.setFont(Theme.font(Font.PLAIN, 15));
        lead.setForeground(new Color(0xD5E3F7));
        middle.add(headline);
        middle.add(Box.createVerticalStrut(12));
        middle.add(lead);
        middle.add(Box.createVerticalStrut(30));
        for (String feature : new String[]{
                "Register and find patients in seconds",
                "Book appointments without double-booking",
                "Role-based access to medical records",
                "Reports with one-click Excel export"}) {
            JLabel item = new JLabel(feature, Icons.get("check", 18, new Color(0x7FD8A0)), SwingConstants.LEFT);
            item.setIconTextGap(12);
            item.setFont(Theme.font(Font.PLAIN, 14));
            item.setForeground(Color.WHITE);
            middle.add(item);
            middle.add(Box.createVerticalStrut(14));
        }
        JPanel middleWrap = UI.transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;
        middleWrap.add(middle, c);

        JLabel foot = new JLabel("Educational prototype · use fictional data only");
        foot.setFont(Theme.font(Font.PLAIN, 12));
        foot.setForeground(new Color(255, 255, 255, 150));

        panel.add(brand, BorderLayout.NORTH);
        panel.add(middleWrap, BorderLayout.CENTER);
        panel.add(foot, BorderLayout.SOUTH);
        return panel;
    }

    private JComponent formPanel() {
        JPanel form = UI.transparent(null);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(Theme.font(Font.BOLD, 28));
        JLabel sub = UI.muted("Sign in to continue to your workspace");
        sub.setFont(Theme.font(Font.PLAIN, 14));

        username.putClientProperty("JTextField.leadingIcon", Icons.get("user", 16, Theme.muted()));
        username.setText(AppPrefs.lastUser());
        password.putClientProperty("JTextField.placeholderText", "Password");
        password.putClientProperty("JTextField.leadingIcon", Icons.get("lock", 16, Theme.muted()));
        password.putClientProperty("JPasswordField.showRevealButton", true);
        password.putClientProperty("FlatLaf.style", "margin:6,8,6,8");
        for (JComponent f : new JComponent[]{username, password, signIn}) {
            f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            f.setPreferredSize(new Dimension(340, 42));
            f.setAlignmentX(LEFT_ALIGNMENT);
        }
        signIn.setEnabled(false);
        error.setForeground(Theme.CRITICAL);
        error.setFont(Theme.font(Font.PLAIN, 12.5f));

        for (JComponent l : new JComponent[]{welcome, sub, error, hint}) l.setAlignmentX(LEFT_ALIGNMENT);
        form.add(welcome);
        form.add(Box.createVerticalStrut(6));
        form.add(sub);
        form.add(Box.createVerticalStrut(32));
        form.add(label("Username"));
        form.add(Box.createVerticalStrut(6));
        form.add(username);
        form.add(Box.createVerticalStrut(16));
        form.add(label("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(password);
        form.add(Box.createVerticalStrut(10));
        form.add(error);
        form.add(Box.createVerticalStrut(10));
        form.add(signIn);
        form.add(Box.createVerticalStrut(14));
        form.add(hint);
        form.setPreferredSize(new Dimension(340, 420));
        form.setMaximumSize(new Dimension(340, 420));

        JPanel center = UI.transparent(new GridBagLayout());
        center.add(form);

        status.setIcon(dot(Theme.muted()));
        status.setIconTextGap(8);
        JPanel south = UI.transparent(new FlowLayout(FlowLayout.CENTER));
        south.add(status);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(30, 40, 24, 40));
        panel.add(center, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(Font.BOLD, 12.5f));
        l.setForeground(Theme.muted());
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static Icon dot(Color color) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fill(new Ellipse2D.Float(x, y + 1, 8, 8));
                g2.dispose();
            }
            public int getIconWidth() { return 8; }
            public int getIconHeight() { return 10; }
        };
    }

    /** Chooses the database, creates missing tables, and checks whether the demo login still works. */
    private void connect() {
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() throws Exception {
                DatabaseConnection.initialize();
                DatabaseInitializer.run();
                return users.authenticate(DatabaseInitializer.DEFAULT_ADMIN,
                        DatabaseInitializer.DEFAULT_ADMIN_PASSWORD.toCharArray()).isPresent();
            }

            @Override protected void done() {
                try {
                    boolean defaultLogin = get();
                    ready = true;
                    signIn.setEnabled(true);
                    if (DatabaseConnection.isEmbedded()) {
                        status.setText("Built-in demo database · MySQL not found");
                        status.setIcon(dot(Theme.WARNING));
                    } else {
                        status.setText("Connected to MySQL");
                        status.setIcon(dot(Theme.GOOD));
                    }
                    if (defaultLogin) {
                        hint.setText("Demo login:  " + DatabaseInitializer.DEFAULT_ADMIN + "  /  "
                                + DatabaseInitializer.DEFAULT_ADMIN_PASSWORD);
                    }
                    (username.getText().isEmpty() ? username : password).requestFocusInWindow();
                } catch (Exception ex) {
                    status.setText("Database unavailable");
                    status.setIcon(dot(Theme.CRITICAL));
                    error.setText("<html>" + Errors.friendly(ex) + "</html>");
                    Errors.unwrap(ex).printStackTrace();
                }
            }
        }.execute();
    }

    private void signIn() {
        if (!ready) return;
        String name = username.getText().trim();
        char[] pw = password.getPassword();
        if (name.isEmpty() || pw.length == 0) {
            error.setText("Enter your username and password");
            return;
        }
        signIn.setEnabled(false);
        signIn.setText("Signing in…");
        error.setText(" ");
        new SwingWorker<Optional<User>, Void>() {
            @Override protected Optional<User> doInBackground() throws Exception {
                try {
                    return users.authenticate(name, pw);
                } finally {
                    Arrays.fill(pw, '\0');
                }
            }

            @Override protected void done() {
                signIn.setEnabled(true);
                signIn.setText("Sign in");
                try {
                    Optional<User> user = get();
                    if (user.isEmpty()) {
                        error.setText("Incorrect username or password");
                        password.selectAll();
                        password.requestFocusInWindow();
                        return;
                    }
                    Session.login(user.get());
                    AppPrefs.setLastUser(name);
                    dispose();
                    new MainFrame("dashboard").setVisible(true);
                } catch (Exception ex) {
                    error.setText(Errors.friendly(ex));
                }
            }
        }.execute();
    }
}
