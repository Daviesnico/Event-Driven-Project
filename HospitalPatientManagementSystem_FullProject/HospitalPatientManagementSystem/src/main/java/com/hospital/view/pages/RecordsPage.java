package com.hospital.view.pages;

import com.hospital.dao.MedicalRecordDAO;
import com.hospital.model.MedicalRecord;
import com.hospital.util.Session;
import com.hospital.view.dialogs.RecordDialog;
import com.hospital.view.ui.Toast;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.Callable;

public class RecordsPage extends TablePage<MedicalRecord> {
    private final MedicalRecordDAO dao = new MedicalRecordDAO();
    private final JButton edit = UI.secondary("Open", "edit");
    private final JButton delete = UI.danger("Delete", "trash");

    public RecordsPage() {
        super("record", "records", "Search patient, doctor or diagnosis", "No medical records match your search",
                "Visit date", "Patient", "Doctor", "Diagnosis", "Prescription");
        table.useAvatarColumn(1);
        table.setWidths(110, 200, 190, 260, 260);

        JButton add = UI.primary("New record", "plus");
        rowActions.add(edit);
        if (Session.canDelete()) rowActions.add(delete);
        actions.add(add);
        add.addActionListener(e -> RecordDialog.open(this, null, -1, () -> {
            refresh();
            Toast.success(this, "Medical record saved");
        }));
        edit.addActionListener(e -> open(selected()));
        delete.addActionListener(e -> delete(selected()));
        popupItem("Open record", "edit", this::open);
        if (Session.canDelete()) popupItem("Delete", "trash", this::delete);
        selectionChanged(null);
    }

    @Override public String title() { return "Medical Records"; }
    @Override public String subtitle() { return "Diagnoses, treatment notes and prescriptions"; }

    @Override
    protected Callable<List<MedicalRecord>> loader(String query) {
        return () -> dao.find(query);
    }

    @Override
    protected Object[] toRow(MedicalRecord r) {
        return new Object[]{r.visitDate(), r.patientName(), r.doctorName(), r.diagnosis(), r.prescription()};
    }

    @Override
    protected void selectionChanged(MedicalRecord r) {
        edit.setEnabled(r != null);
        delete.setEnabled(r != null);
    }

    @Override
    protected void open(MedicalRecord r) {
        if (r == null) return;
        RecordDialog.open(this, r, r.patientId(), () -> {
            refresh();
            Toast.success(this, "Medical record updated");
        });
    }

    private void delete(MedicalRecord r) {
        if (r == null || !UI.confirm(this, "Delete record", "Delete this medical record for " + r.patientName() + "?")) return;
        UI.async(this, () -> { dao.delete(r.id()); return null; }, ok -> {
            refresh();
            Toast.success(this, "Medical record deleted");
        });
    }
}
