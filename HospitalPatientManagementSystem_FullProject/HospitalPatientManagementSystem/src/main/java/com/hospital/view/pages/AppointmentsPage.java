package com.hospital.view.pages;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;
import com.hospital.util.Session;
import com.hospital.view.dialogs.AppointmentDialog;
import com.hospital.view.dialogs.RecordDialog;
import com.hospital.view.ui.Fmt;
import com.hospital.view.ui.Toast;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.Callable;

public class AppointmentsPage extends TablePage<Appointment> {
    private static final String[] STATUS_LABELS = {"All statuses", "Booked", "Completed", "Cancelled"};
    private static final String[] RANGE_LABELS = {"Upcoming", "Today", "Past", "All dates"};
    private static final AppointmentDAO.Range[] RANGES = {
            AppointmentDAO.Range.UPCOMING, AppointmentDAO.Range.TODAY, AppointmentDAO.Range.PAST, AppointmentDAO.Range.ALL};

    private final AppointmentDAO dao = new AppointmentDAO();
    private final JComboBox<String> status = new JComboBox<>(STATUS_LABELS);
    private final JComboBox<String> range = new JComboBox<>(RANGE_LABELS);
    private final JButton complete = UI.secondary("Complete", "check");
    private final JButton cancel = UI.secondary("Cancel", "x");
    private final JButton reschedule = UI.secondary("Reschedule", "edit");
    private final JButton delete = UI.danger("Delete", "trash");

    public AppointmentsPage() {
        super("appointment", "appointments", "Search patient, doctor or reason", "No appointments for this filter",
                "Date", "Time", "Patient", "Doctor", "Reason", "Status");
        table.useAvatarColumn(2);
        table.useStatusColumn(5);
        table.setWidths(110, 70, 210, 200, 220, 130);

        filters.add(range);
        filters.add(status);
        range.addActionListener(e -> refresh());
        status.addActionListener(e -> refresh());

        JButton book = UI.primary("Book appointment", "plus");
        rowActions.add(complete);
        rowActions.add(cancel);
        rowActions.add(reschedule);
        if (Session.canDelete()) rowActions.add(delete);
        actions.add(book);

        book.addActionListener(e -> AppointmentDialog.open(this, null, -1, () -> {
            refresh();
            Toast.success(this, "Appointment booked");
        }));
        complete.addActionListener(e -> complete(selected()));
        cancel.addActionListener(e -> cancel(selected()));
        reschedule.addActionListener(e -> open(selected()));
        delete.addActionListener(e -> delete(selected()));

        popupItem("Mark as completed", "check", this::complete);
        popupItem("Cancel appointment", "x", this::cancel);
        popupItem("Reschedule", "edit", this::open);
        if (Session.canDelete()) popupItem("Delete", "trash", this::delete);
        selectionChanged(null);
    }

    @Override public String title() { return "Appointments"; }
    @Override public String subtitle() { return "Book, reschedule and track patient visits"; }

    @Override
    protected Callable<List<Appointment>> loader(String query) {
        int s = status.getSelectedIndex();
        String statusFilter = s <= 0 ? null : new String[]{null, Appointment.BOOKED, Appointment.COMPLETED, Appointment.CANCELLED}[s];
        AppointmentDAO.Range r = RANGES[Math.max(0, range.getSelectedIndex())];
        return () -> dao.find(query, statusFilter, r);
    }

    @Override
    protected Object[] toRow(Appointment a) {
        return new Object[]{a.date(), a.time(), a.patientName(), a.doctorName(), a.reason(), a.status()};
    }

    @Override
    protected void selectionChanged(Appointment a) {
        boolean booked = a != null && Appointment.BOOKED.equals(a.status());
        complete.setEnabled(booked);
        cancel.setEnabled(booked);
        reschedule.setEnabled(a != null && !Appointment.COMPLETED.equals(a.status()));
        delete.setEnabled(a != null);
    }

    @Override
    protected void open(Appointment a) {
        if (a == null) return;
        if (Appointment.COMPLETED.equals(a.status())) {
            JOptionPane.showMessageDialog(this, "Completed appointments can't be rescheduled.", "Reschedule", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        AppointmentDialog.open(this, a, a.patientId(), () -> {
            refresh();
            Toast.success(this, "Appointment updated");
        });
    }

    private void complete(Appointment a) {
        if (a == null || !Appointment.BOOKED.equals(a.status())) return;
        UI.async(this, () -> { dao.setStatus(a.id(), Appointment.COMPLETED); return null; }, ok -> {
            refresh();
            if (Session.canViewRecords() && JOptionPane.showConfirmDialog(this,
                    "Visit marked as completed. Add a medical record for " + a.patientName() + " now?",
                    "Appointment completed", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                RecordDialog.open(this, null, a.patientId(), () -> Toast.success(this, "Medical record saved"));
            } else {
                Toast.success(this, "Appointment marked as completed");
            }
        });
    }

    private void cancel(Appointment a) {
        if (a == null || !Appointment.BOOKED.equals(a.status())) return;
        if (!UI.confirm(this, "Cancel appointment", "Cancel " + a.patientName() + "'s appointment with " + a.doctorName()
                + " on " + Fmt.date(a.date()) + " at " + Fmt.time(a.time()) + "?")) return;
        UI.async(this, () -> { dao.setStatus(a.id(), Appointment.CANCELLED); return null; }, ok -> {
            refresh();
            Toast.success(this, "Appointment cancelled");
        });
    }

    private void delete(Appointment a) {
        if (a == null || !UI.confirm(this, "Delete appointment", "Permanently delete this appointment record?")) return;
        UI.async(this, () -> { dao.delete(a.id()); return null; }, ok -> {
            refresh();
            Toast.success(this, "Appointment deleted");
        });
    }
}
