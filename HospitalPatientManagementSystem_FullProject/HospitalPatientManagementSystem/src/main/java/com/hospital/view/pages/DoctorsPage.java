package com.hospital.view.pages;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;
import com.hospital.util.Session;
import com.hospital.view.dialogs.DoctorDialog;
import com.hospital.view.ui.Toast;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.Callable;

public class DoctorsPage extends TablePage<Doctor> {
    private final DoctorDAO dao = new DoctorDAO();
    private final JButton edit = UI.secondary("Edit", "edit");
    private final JButton delete = UI.danger("Delete", "trash");

    public DoctorsPage() {
        super("doctor", "doctors", "Search name, doctor no. or specialty", "No doctors match your search",
                "Doctor no.", "Name", "Specialization", "Phone", "Availability");
        table.useAvatarColumn(1);
        table.setWidths(100, 230, 200, 150, 220);

        JButton add = UI.primary("Add doctor", "plus");
        rowActions.add(edit);
        if (Session.canDelete()) rowActions.add(delete);
        actions.add(add);
        add.addActionListener(e -> {
            if (new DoctorDialog(this, null).showDialog()) {
                refresh();
                Toast.success(this, "Doctor added");
            }
        });
        edit.addActionListener(e -> open(selected()));
        delete.addActionListener(e -> delete(selected()));
        popupItem("Edit details", "edit", this::open);
        if (Session.canDelete()) popupItem("Delete", "trash", this::delete);
        selectionChanged(null);
    }

    @Override public String title() { return "Doctors"; }
    @Override public String subtitle() { return "Medical staff, their specialties and availability"; }

    @Override
    protected Callable<List<Doctor>> loader(String query) {
        return () -> dao.findAll(query);
    }

    @Override
    protected Object[] toRow(Doctor d) {
        return new Object[]{d.getCode(), d.getFullName(), d.getSpecialization(), d.getPhone(), d.getAvailability()};
    }

    @Override
    protected void selectionChanged(Doctor d) {
        edit.setEnabled(d != null);
        delete.setEnabled(d != null);
    }

    @Override
    protected void open(Doctor d) {
        if (d != null && new DoctorDialog(this, d).showDialog()) {
            refresh();
            Toast.success(this, "Doctor details updated");
        }
    }

    private void delete(Doctor d) {
        if (d == null || !UI.confirm(this, "Delete doctor", "Delete " + d.getFullName() + "?\nThis can't be undone.")) return;
        UI.async(this, () -> { dao.delete(d.getId()); return null; }, ok -> {
            refresh();
            Toast.success(this, "Doctor deleted");
        });
    }
}
