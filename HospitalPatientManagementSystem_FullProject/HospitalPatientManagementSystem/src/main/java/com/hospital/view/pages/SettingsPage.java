package com.hospital.view.pages;

import com.hospital.dao.UserDAO;
import com.hospital.model.User;
import com.hospital.util.AppPrefs;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.Session;
import com.hospital.util.Validation;
import com.hospital.view.ui.Card;
import com.hospital.view.ui.DataTable;
import com.hospital.view.ui.FormDialog;
import com.hospital.view.ui.Icons;
import com.hospital.view.ui.Theme;
import com.hospital.view.ui.Toast;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Arrays;
import java.util.List;

public class SettingsPage extends JPanel implements Page {
    private final UserDAO users = new UserDAO();
    private final Runnable onThemeChanged;
    private final DataTable userTable = new DataTable("Username", "Role", "Created");
    private List<User> userRows = List.of();

    public SettingsPage(Runnable onThemeChanged) {
        super(new BorderLayout());
        this.onThemeChanged = onThemeChanged;
        setOpaque(false);
        JPanel grid = UI.transparent(new GridBagLayout());
        add(UI.fitScroll(grid), BorderLayout.CENTER);

        JPanel left = UI.transparent(new BorderLayout(0, 16));
        left.add(appearanceCard(), BorderLayout.NORTH);
        left.add(accountCard(), BorderLayout.CENTER);

        JPanel right = UI.transparent(new BorderLayout(0, 16));
        right.add(databaseCard(), BorderLayout.NORTH);
        if (Session.isAdmin()) right.add(usersCard(), BorderLayout.CENTER);

        // Equal small preferred widths so the 50/50 weights decide the split.
        left.setPreferredSize(new Dimension(100, left.getPreferredSize().height));
        right.setPreferredSize(new Dimension(100, Math.max(left.getPreferredSize().height, 420)));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 0.5;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 16);
        grid.add(left, c);
        c.gridx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        grid.add(right, c);
    }

    @Override public String title() { return "Settings"; }
    @Override public String subtitle() { return "Appearance, your account, the database and user access"; }

    @Override
    public void refresh() {
        if (!Session.isAdmin()) return;
        UI.async(this, users::findAll, list -> {
            userRows = list;
            userTable.model().setRowCount(0);
            for (User u : list) {
                userTable.model().addRow(new Object[]{u.username(), u.roleLabel(),
                        u.createdAt() == null ? null : u.createdAt().toLocalDate()});
            }
        });
    }

    private Card appearanceCard() {
        JToggleButton light = themeTile("Light", "sun", !Theme.isDark());
        JToggleButton dark = themeTile("Dark", "moon", Theme.isDark());
        ButtonGroup group = new ButtonGroup();
        group.add(light);
        group.add(dark);
        light.addActionListener(e -> setDark(false));
        dark.addActionListener(e -> setDark(true));
        JPanel tiles = UI.transparent(new GridLayout(1, 2, 12, 0));
        tiles.add(light);
        tiles.add(dark);
        return Card.titled("Appearance", "Choose how the application looks", tiles);
    }

    private JToggleButton themeTile(String text, String icon, boolean selected) {
        JToggleButton b = new JToggleButton(text, Icons.get(icon, 20, Theme.text()), selected);
        b.setIconTextGap(10);
        b.setFont(Theme.font(Font.BOLD, 13));
        b.setPreferredSize(new Dimension(120, 54));
        b.setFocusable(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style", "arc:12; selectedBackground:" + (Theme.isDark() ? "#23395B" : "#E4EEFB"));
        return b;
    }

    private void setDark(boolean dark) {
        if (dark == Theme.isDark()) return;
        AppPrefs.setDarkTheme(dark);
        SwingUtilities.invokeLater(onThemeChanged);
    }

    private Card accountCard() {
        User me = Session.user();
        JPasswordField current = password("Current password");
        JPasswordField fresh = password("New password (6+ characters)");
        JPasswordField confirm = password("Repeat new password");
        JLabel status = UI.muted(" ");
        JButton update = UI.primary("Update password", "lock");

        JPanel body = UI.transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 10, 0);
        body.add(keyValue("Username", me == null ? "" : me.username()), c);
        body.add(keyValue("Role", me == null ? "" : me.roleLabel()), c);
        c.insets = new Insets(10, 0, 8, 0);
        body.add(UI.h2("Change password"), c);
        c.insets = new Insets(0, 0, 8, 0);
        body.add(current, c);
        body.add(fresh, c);
        body.add(confirm, c);
        body.add(UI.row(12, update, status), c);
        c.weighty = 1;
        body.add(Box.createGlue(), c);

        update.addActionListener(e -> {
            char[] cur = current.getPassword(), pw = fresh.getPassword(), again = confirm.getPassword();
            String problem = Validation.passwordProblem(pw);
            if (problem == null && !Arrays.equals(pw, again)) problem = "New passwords don't match";
            if (problem != null) {
                status.setForeground(Theme.CRITICAL);
                status.setText(problem);
                return;
            }
            update.setEnabled(false);
            UI.async(this, () -> {
                if (users.authenticate(me.username(), cur).isEmpty()) return false;
                users.changePassword(me.id(), pw);
                return true;
            }, ok -> {
                update.setEnabled(true);
                if (ok) {
                    current.setText("");
                    fresh.setText("");
                    confirm.setText("");
                    status.setText(" ");
                    Toast.success(this, "Password updated");
                } else {
                    status.setForeground(Theme.CRITICAL);
                    status.setText("Current password is incorrect");
                }
            });
        });
        return Card.titled("Your account", "Signed-in user details", body);
    }

    private Card databaseCard() {
        boolean embedded = DatabaseConnection.isEmbedded();
        JPanel body = UI.transparent(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 10, 0);
        body.add(keyValue("Engine", DatabaseConnection.describe()), c);
        body.add(keyValue("Location", DatabaseConnection.url().replaceFirst(";.*$", "").replaceFirst("\\?.*$", "")), c);
        JPanel statusRow = UI.transparent(new BorderLayout(10, 0));
        JLabel key = UI.muted("Status");
        key.setPreferredSize(new Dimension(90, 20));
        statusRow.add(key, BorderLayout.WEST);
        statusRow.add(dotLabel(embedded ? "Demo mode (MySQL not reachable)" : "Connected", embedded ? Theme.WARNING : Theme.GOOD));
        body.add(statusRow, c);
        if (embedded) {
            JTextArea note = new JTextArea("Records are stored on this computer in the .hospital-pms folder. To use MySQL, "
                    + "run database/database.sql, set DB_URL, DB_USER and DB_PASSWORD, then restart the application.");
            note.setLineWrap(true);
            note.setWrapStyleWord(true);
            note.setEditable(false);
            note.setOpaque(false);
            note.setFocusable(false);
            note.setFont(Theme.font(Font.PLAIN, 12.5f));
            note.setForeground(Theme.muted());
            body.add(note, c);
        }
        JButton test = UI.secondary("Test connection", "database");
        test.addActionListener(e -> UI.async(this, DatabaseConnection::testConnection, ok -> {
            if (ok) Toast.success(this, "Database connection is working");
            else UI.error(this, new IllegalStateException("The database could not be reached."));
        }));
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.NONE;
        body.add(test, c);
        return Card.titled("Database", "Where hospital data is stored", body);
    }

    private Card usersCard() {
        userTable.useAvatarColumn(0);
        userTable.setEmptyText("No users");
        JButton add = UI.primary("Add user", "plus");
        JButton remove = UI.danger("Remove", "trash");
        remove.setEnabled(false);
        userTable.getSelectionModel().addListSelectionListener(e -> remove.setEnabled(selectedUser() != null));
        add.addActionListener(e -> {
            if (new UserDialog(this).showDialog()) {
                refresh();
                Toast.success(this, "User account created");
            }
        });
        remove.addActionListener(e -> {
            User u = selectedUser();
            if (u == null) return;
            if (Session.user() != null && u.id() == Session.user().id()) {
                JOptionPane.showMessageDialog(this, "You can't remove the account you're signed in with.");
                return;
            }
            if (!UI.confirm(this, "Remove user", "Remove the account \"" + u.username() + "\"?")) return;
            UI.async(this, () -> { users.delete(u.id()); return null; }, ok -> {
                refresh();
                Toast.success(this, "User removed");
            });
        });
        return Card.titled("Users & roles", "Administrators manage who can sign in", UI.scroll(userTable), remove, add);
    }

    private User selectedUser() {
        int view = userTable.getSelectedRow();
        if (view < 0) return null;
        int model = userTable.convertRowIndexToModel(view);
        return model < userRows.size() ? userRows.get(model) : null;
    }

    private static JPasswordField password(String placeholder) {
        JPasswordField f = new JPasswordField();
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.putClientProperty("JPasswordField.showRevealButton", true);
        f.putClientProperty("FlatLaf.style", "margin:6,8,6,8");
        return f;
    }

    private static JPanel keyValue(String key, String value) {
        JPanel row = UI.transparent(new BorderLayout(10, 0));
        JLabel k = UI.muted(key);
        k.setPreferredSize(new Dimension(90, 20));
        JLabel v = UI.text(value);
        v.setToolTipText(value);
        row.add(k, BorderLayout.WEST);
        row.add(v, BorderLayout.CENTER);
        return row;
    }

    private static JLabel dotLabel(String text, Color color) {
        JLabel l = UI.text(text);
        l.setIcon(new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fill(new Ellipse2D.Float(x, y + 1, 8, 8));
                g2.dispose();
            }
            public int getIconWidth() { return 8; }
            public int getIconHeight() { return 10; }
        });
        l.setIconTextGap(8);
        return l;
    }

    /** Creates a sign-in account with a role. */
    private final class UserDialog extends FormDialog {
        private final JTextField username = UI.field("e.g. j.doe");
        private final JComboBox<String> role = new JComboBox<>(new String[]{"Receptionist", "Doctor", "Administrator"});
        private final JPasswordField pw = password("6+ characters");
        private final JPasswordField again = password("Repeat password");
        private String name;
        private char[] secret;
        private String roleCode;

        UserDialog(Component owner) {
            super(owner, "Add user", "Receptionists can't open medical records; only administrators can delete.", "Create user");
            addFields("Username", username, "Role", role);
            addFields("Password", pw, "Confirm password", again);
        }

        @Override protected String validateForm() {
            name = username.getText().trim();
            secret = pw.getPassword();
            if (!Validation.validUsername(name)) return "Username: 3–60 letters, digits, dots, dashes or underscores";
            String problem = Validation.passwordProblem(secret);
            if (problem != null) return problem;
            if (!Arrays.equals(secret, again.getPassword())) return "Passwords don't match";
            roleCode = new String[]{User.RECEPTIONIST, User.DOCTOR, User.ADMIN}[role.getSelectedIndex()];
            return null;
        }

        @Override protected void persist() throws Exception {
            users.insert(name, secret, roleCode);
        }
    }
}
