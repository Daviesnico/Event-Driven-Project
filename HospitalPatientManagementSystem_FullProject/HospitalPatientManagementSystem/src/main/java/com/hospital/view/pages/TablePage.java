package com.hospital.view.pages;

import com.hospital.view.ui.Card;
import com.hospital.view.ui.DataTable;
import com.hospital.view.ui.Icons;
import com.hospital.view.ui.Theme;
import com.hospital.view.ui.UI;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * A searchable list screen: a toolbar (search, filters, actions) above a table in a card.
 * Typing in the search box reloads the list after a short pause; double-click or Enter opens
 * a row; right-click shows the row's actions.
 */
public abstract class TablePage<T> extends JPanel implements Page {
    protected final DataTable table;
    protected final JTextField search;
    protected final JPanel filters = UI.row(8);
    protected final JPanel actions = UI.row(8);
    /** Actions on the selected row, shown in the list's header. */
    protected final JPanel rowActions = UI.row(6);
    protected List<T> rows = new ArrayList<>();
    private final JLabel count = new JLabel(" ");
    private final JPopupMenu popup = new JPopupMenu();
    private final String singular;
    private final String plural;
    private final Timer debounce = new Timer(250, e -> refresh());

    protected TablePage(String singular, String plural, String searchHint, String emptyText, String... columns) {
        super(new BorderLayout(0, 16));
        this.singular = singular;
        this.plural = plural;
        setOpaque(false);
        table = new DataTable(columns);
        table.setEmptyText(emptyText);
        search = UI.search(searchHint);

        debounce.setRepeats(false);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { debounce.restart(); }
            public void removeUpdate(DocumentEvent e) { debounce.restart(); }
            public void changedUpdate(DocumentEvent e) { debounce.restart(); }
        });

        JPanel left = UI.row(10, search, filters);
        JPanel toolbar = UI.transparent(new BorderLayout(12, 0));
        toolbar.add(left, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        count.setFont(Theme.font(Font.BOLD, 14));
        count.setForeground(Theme.text());
        count.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        JPanel cardHead = UI.transparent(new BorderLayout());
        cardHead.add(count, BorderLayout.WEST);
        rowActions.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        cardHead.add(rowActions, BorderLayout.EAST);
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(12, 4, 4, 4));
        card.add(cardHead, BorderLayout.NORTH);
        card.add(UI.scroll(table), BorderLayout.CENTER);

        add(toolbar, BorderLayout.NORTH);
        add(card, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selectionChanged(selected());
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e) && selected() != null) open(selected());
            }
            @Override public void mousePressed(MouseEvent e) { maybePopup(e); }
            @Override public void mouseReleased(MouseEvent e) { maybePopup(e); }
        });
        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "openRow");
        table.getActionMap().put("openRow", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (selected() != null) open(selected());
            }
        });
    }

    private void maybePopup(MouseEvent e) {
        if (!e.isPopupTrigger() || popup.getComponentCount() == 0) return;
        int row = table.rowAtPoint(e.getPoint());
        if (row < 0) return;
        table.setRowSelectionInterval(row, row);
        popup.show(table, e.getX(), e.getY());
    }

    /** Adds an entry to the right-click menu, run against the selected row. */
    protected void popupItem(String text, String icon, Consumer<T> action) {
        JMenuItem item = new JMenuItem(text, Icons.get(icon, 16, null));
        item.addActionListener(e -> {
            T t = selected();
            if (t != null) action.accept(t);
        });
        popup.add(item);
    }

    /** Builds the background query for the current search text and filters (called on the event thread). */
    protected abstract Callable<List<T>> loader(String query);

    protected abstract Object[] toRow(T item);

    /** Opens a row for viewing or editing. */
    protected abstract void open(T item);

    protected void selectionChanged(T item) { }

    protected T selected() {
        int view = table.getSelectedRow();
        if (view < 0) return null;
        int model = table.convertRowIndexToModel(view);
        return model < rows.size() ? rows.get(model) : null;
    }

    @Override
    public void refresh() {
        UI.async(this, loader(search.getText()), list -> {
            rows = list;
            table.model().setRowCount(0);
            for (T item : list) table.model().addRow(toRow(item));
            count.setText(list.size() + " " + (list.size() == 1 ? singular : plural));
            selectionChanged(null);
        });
    }
}
