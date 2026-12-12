package com.hospital.view.dialogs;

import com.hospital.dao.AppointmentDAO;
import com.hospital.model.Appointment;
import com.hospital.util.Validation;
import com.hospital.view.ui.DateField;
import com.hospital.view.ui.FormDialog;
import com.hospital.view.ui.Item;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDialog extends FormDialog {
    private final AppointmentDAO dao = new AppointmentDAO();
    private final Appointment existing;
    private final JComboBox<Item> patient;
    private final JComboBox<Item> doctor;
    private final DateField date;
    private final JComboBox<LocalTime> time = new JComboBox<>(slots());
    private final JTextArea reason = UI.area(3);
    private Appointment result;

    /** Loads the patient and doctor lists, then shows the dialog. Calls {@code onSaved} after a save. */
    public static void open(Component owner, Appointment existing, long patientId, Runnable onSaved) {
        UI.async(owner, Lookups::load, lookups -> {
            if (lookups.patients().isEmpty() || lookups.doctors().isEmpty()) {
                JOptionPane.showMessageDialog(owner, "Register at least one patient and one doctor before booking.",
                        "Book appointment", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (new AppointmentDialog(owner, existing, patientId, lookups).showDialog()) onSaved.run();
        });
    }

    private AppointmentDialog(Component owner, Appointment existing, long patientId, Lookups lookups) {
        super(owner, existing == null ? "Book appointment" : "Reschedule appointment",
                "Each doctor can see one patient per time slot.", existing == null ? "Book" : "Save changes");
        this.existing = existing;
        patient = Lookups.combo(lookups.patients(), existing != null ? existing.patientId() : patientId);
        doctor = Lookups.combo(lookups.doctors(), existing != null ? existing.doctorId() : -1);
        date = new DateField(existing != null ? existing.date() : LocalDate.now().plusDays(1));
        time.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, v == null ? "" : v.toString(), i, s, f);
            }
        });
        time.setMaximumRowCount(12);
        time.setSelectedItem(existing != null ? existing.time() : LocalTime.of(9, 0));
        addField("Patient", patient);
        addField("Doctor", doctor);
        addFields("Date", date, "Time", time);
        addField("Reason for visit", reason);
        if (existing != null) reason.setText(existing.reason());
    }

    private static LocalTime[] slots() {
        List<LocalTime> out = new ArrayList<>();
        for (LocalTime t = LocalTime.of(8, 0); !t.isAfter(LocalTime.of(17, 30)); t = t.plusMinutes(30)) out.add(t);
        return out.toArray(new LocalTime[0]);
    }

    @Override
    protected String validateForm() {
        LocalDate d = date.getDate();
        LocalTime t = (LocalTime) time.getSelectedItem();
        String r = reason.getText().trim();
        boolean dateChanged = existing == null || !existing.date().equals(d);
        if (dateChanged && d.isBefore(LocalDate.now())) return "Pick today or a future date";
        if (d.equals(LocalDate.now()) && t != null && t.isBefore(LocalTime.now()) && dateChanged) return "That time has already passed today";
        String err = Validation.required(r, "Reason for visit");
        if (err != null) return err;
        if (r.length() > 255) return "Keep the reason under 255 characters";
        result = Appointment.draft(existing == null ? 0 : existing.id(),
                ((Item) patient.getSelectedItem()).id(), ((Item) doctor.getSelectedItem()).id(), d, t, r);
        return null;
    }

    @Override
    protected void persist() throws Exception {
        dao.save(result);
    }
}
