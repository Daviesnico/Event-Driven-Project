package com.hospital.view.pages;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import com.hospital.util.Session;
import com.hospital.view.dialogs.AppointmentDialog;
import com.hospital.view.dialogs.PatientDialog;
import com.hospital.view.dialogs.RecordDialog;
import com.hospital.view.ui.Toast;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.Callable;

public class PatientsPage extends TablePage<Patient> {
    private final PatientDAO dao = new PatientDAO();
    private final JButton book = UI.secondary("Book appointment", "calendar");
    private final JButton edit = UI.secondary("Edit", "edit");
    private final JButton delete = UI.danger("Delete", "trash");

    public PatientsPage() {
        super("patient", "patients", "Search name, patient no. or phone", "No patients match your search",
                "Patient no.", "Full name", "Age", "Sex", "Phone", "Address", "Registered");
        table.useAvatarColumn(1);
        table.setWidths(110, 220, 60, 80, 140, 260, 110);

        JButton add = UI.primary("New patient", "plus");
        rowActions.add(book);
        rowActions.add(edit);
        if (Session.canDelete()) rowActions.add(delete);
        actions.add(add);
        add.addActionListener(e -> create());
        edit.addActionListener(e -> open(selected()));
        delete.addActionListener(e -> delete(selected()));
        book.addActionListener(e -> book(selected()));

        popupItem("Edit details", "edit", this::open);
        popupItem("Book appointment", "calendar", this::book);
        if (Session.canViewRecords()) {
            popupItem("Add medical record", "records", p -> RecordDialog.open(this, null, p.getId(),
                    () -> Toast.success(this, "Medical record saved for " + p.getFullName())));
        }
        if (Session.canDelete()) popupItem("Delete", "trash", this::delete);
        selectionChanged(null);
    }

    @Override public String title() { return "Patients"; }
    @Override public String subtitle() { return "Register patients and keep their details up to date"; }

    @Override
    protected Callable<List<Patient>> loader(String query) {
        return () -> dao.findAll(query);
    }

    @Override
    protected Object[] toRow(Patient p) {
        return new Object[]{p.getCode(), p.getFullName(), p.getAge(), p.getSex(), p.getPhone(), p.getAddress(), p.getRegisteredOn()};
    }

    @Override
    protected void selectionChanged(Patient p) {
        book.setEnabled(p != null);
        edit.setEnabled(p != null);
        delete.setEnabled(p != null);
    }

    private void create() {
        if (new PatientDialog(this, null).showDialog()) {
            refresh();
            Toast.success(this, "Patient registered");
        }
    }

    @Override
    protected void open(Patient p) {
        if (p != null && new PatientDialog(this, p).showDialog()) {
            refresh();
            Toast.success(this, "Patient details updated");
        }
    }

    private void book(Patient p) {
        if (p == null) return;
        AppointmentDialog.open(this, null, p.getId(), () -> Toast.success(this, "Appointment booked for " + p.getFullName()));
    }

    private void delete(Patient p) {
        if (p == null || !UI.confirm(this, "Delete patient", "Delete " + p.getFullName() + " (" + p.getCode() + ")?\nThis can't be undone.")) return;
        UI.async(this, () -> { dao.delete(p.getId()); return null; }, ok -> {
            refresh();
            Toast.success(this, "Patient deleted");
        });
    }
}
