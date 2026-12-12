package com.hospital.view.ui;

import com.hospital.util.Errors;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Base class for the create/edit dialogs: a header, a two-column form, an inline error line,
 * and Cancel / Save buttons. Saving runs in the background so the window never freezes.
 */
public abstract class FormDialog extends JDialog {
    private final JPanel form = UI.transparent(new GridBagLayout());
    private final JLabel error = new JLabel(" ");
    private final JButton save;
    private final JButton cancel = UI.secondary("Cancel", null);
    private int row;
    private boolean saved;

    protected FormDialog(Component owner, String title, String subtitle, String saveText) {
        super(SwingUtilities.getWindowAncestor(owner), title, ModalityType.APPLICATION_MODAL);
        save = UI.primary(saveText, "check");

        JPanel header = UI.transparent(null);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setFont(Theme.font(Font.BOLD, 18));
        header.add(t);
        if (subtitle != null) {
            header.add(Box.createVerticalStrut(4));
            header.add(UI.muted(subtitle));
        }
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));

        error.setForeground(Theme.CRITICAL);
        error.setFont(Theme.font(Font.PLAIN, 12.5f));
        JPanel footer = UI.transparent(new BorderLayout(12, 0));
        footer.add(error, BorderLayout.CENTER);
        footer.add(UI.row(8, cancel, save), BorderLayout.EAST);
        footer.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        content.add(header, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);

        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(save);
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /** Adds a field that spans the full width. */
    protected void addField(String label, JComponent field) {
        GridBagConstraints c = constraints(0, 2);
        form.add(labelled(label, field), c);
        row++;
    }

    /** Adds two fields side by side. */
    protected void addFields(String label1, JComponent field1, String label2, JComponent field2) {
        form.add(labelled(label1, field1), constraints(0, 1));
        form.add(labelled(label2, field2), constraints(1, 1));
        row++;
    }

    private GridBagConstraints constraints(int x, int width) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = row;
        c.gridwidth = width;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, x == 1 ? 8 : 0, 14, x == 0 && width == 1 ? 8 : 0);
        return c;
    }

    private JPanel labelled(String label, JComponent field) {
        JPanel p = UI.transparent(new BorderLayout(0, 6));
        JLabel l = new JLabel(label);
        l.setFont(Theme.font(Font.BOLD, 12));
        l.setForeground(Theme.muted());
        p.add(l, BorderLayout.NORTH);
        p.add(field instanceof JTextArea area ? new JScrollPane(area) : field, BorderLayout.CENTER);
        return p;
    }

    /** Checks the input on the event thread. Returns an error message, or null when it is valid. */
    protected abstract String validateForm();

    /** Stores the validated input. Runs on a background thread. */
    protected abstract void persist() throws Exception;

    private void onSave() {
        String problem = validateForm();
        if (problem != null) {
            error.setText(problem);
            return;
        }
        error.setText(" ");
        save.setEnabled(false);
        cancel.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() throws Exception {
                persist();
                return null;
            }

            @Override protected void done() {
                try {
                    get();
                    saved = true;
                    dispose();
                } catch (Exception ex) {
                    error.setText(Errors.friendly(ex));
                    save.setEnabled(true);
                    cancel.setEnabled(true);
                }
            }
        }.execute();
    }

    /** Shows the dialog and returns true when the user saved. */
    public boolean showDialog() {
        pack();
        setSize(Math.max(560, getWidth()), getHeight());
        setLocationRelativeTo(getOwner());
        setVisible(true);
        return saved;
    }
}
