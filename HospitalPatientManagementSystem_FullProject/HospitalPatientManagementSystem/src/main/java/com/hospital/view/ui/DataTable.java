package com.hospital.view.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;

/** A read-only, styled table that shows a message when it has no rows. */
public class DataTable extends JTable {
    private String emptyText = "Nothing to show yet";

    public DataTable(String... columns) {
        super(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }

            @Override public Class<?> getColumnClass(int column) {
                // Lets the sorter compare dates and numbers by value instead of as text.
                for (int r = 0; r < getRowCount(); r++) {
                    Object v = getValueAt(r, column);
                    if (v != null) return v.getClass();
                }
                return Object.class;
            }
        });
        setAutoCreateRowSorter(true);
        setFillsViewportHeight(true);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setBackground(Theme.card());
        setGridColor(Theme.border());
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
        setFocusable(true);

        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Theme.card());
        header.setForeground(Theme.muted());
        header.setFont(Theme.font(Font.BOLD, 12));

        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        setDefaultRenderer(Integer.class, left);
        setDefaultRenderer(Long.class, left);
        setDefaultRenderer(LocalDate.class, new DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) { setText(Fmt.date((LocalDate) value)); }
        });
        setDefaultRenderer(LocalTime.class, new DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) { setText(Fmt.time((LocalTime) value)); }
        });
    }

    public DefaultTableModel model() { return (DefaultTableModel) getModel(); }

    public void setEmptyText(String text) { this.emptyText = text; }

    public void setWidths(int... widths) {
        for (int i = 0; i < widths.length && i < getColumnCount(); i++) {
            getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /** Shows the person's initials next to their name in the given column. */
    public void useAvatarColumn(int column) {
        getColumnModel().getColumn(column).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, focus, r, c);
                setIcon(Icons.avatar(String.valueOf(v), 26));
                setIconTextGap(10);
                setFont(Theme.font(Font.BOLD, 13));
                return this;
            }
        });
    }

    /** Draws the appointment status as a labelled pill in the given column. */
    public void useStatusColumn(int column) {
        getColumnModel().getColumn(column).setCellRenderer(new StatusBadgeRenderer());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() == 0) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(Theme.font(Font.PLAIN, 13.5f));
            g2.setColor(Theme.muted());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(emptyText)) / 2;
            g2.drawString(emptyText, Math.max(16, x), 64);
            g2.dispose();
        }
    }
}
