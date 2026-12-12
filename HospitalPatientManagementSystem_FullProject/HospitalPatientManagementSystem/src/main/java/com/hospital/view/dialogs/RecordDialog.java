package com.hospital.view.dialogs;

import com.hospital.dao.MedicalRecordDAO;
import com.hospital.model.MedicalRecord;
import com.hospital.util.Validation;
import com.hospital.view.ui.DateField;
import com.hospital.view.ui.FormDialog;
import com.hospital.view.ui.Item;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class RecordDialog extends FormDialog {
    private final MedicalRecordDAO dao = new MedicalRecordDAO();
    private final MedicalRecord existing;
    private final JComboBox<Item> patient;
    private final JComboBox<Item> doctor;
    private final DateField visitDate;
    private final JTextArea diagnosis = UI.area(2);
    private final JTextArea treatment = UI.area(3);
    private final JTextArea prescription = UI.area(2);
    private MedicalRecord result;

    public static void open(Component owner, MedicalRecord existing, long patientId, Runnable onSaved) {
        UI.async(owner, Lookups::load, lookups -> {
            if (lookups.patients().isEmpty() || lookups.doctors().isEmpty()) {
                JOptionPane.showMessageDialog(owner, "Register at least one patient and one doctor first.",
                        "Medical record", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (new RecordDialog(owner, existing, patientId, lookups).showDialog()) onSaved.run();
        });
    }

    private RecordDialog(Component owner, MedicalRecord existing, long patientId, Lookups lookups) {
        super(owner, existing == null ? "New medical record" : "Edit medical record",
                "Clinical notes are visible to doctors and administrators only.", "Save record");
        this.existing = existing;
        patient = Lookups.combo(lookups.patients(), existing != null ? existing.patientId() : patientId);
        doctor = Lookups.combo(lookups.doctors(), existing != null ? existing.doctorId() : -1);
        visitDate = new DateField(existing != null ? existing.visitDate() : LocalDate.now());
        addFields("Patient", patient, "Visit date", visitDate);
        addField("Doctor", doctor);
        addField("Diagnosis", diagnosis);
        addField("Treatment notes", treatment);
        addField("Prescription", prescription);
        if (existing != null) {
            diagnosis.setText(existing.diagnosis());
            treatment.setText(existing.treatmentNotes());
            prescription.setText(existing.prescription());
        }
    }

    @Override
    protected String validateForm() {
        LocalDate d = visitDate.getDate();
        if (d.isAfter(LocalDate.now())) return "Visit date can't be in the future";
        String err = Validation.required(diagnosis.getText(), "Diagnosis");
        if (err != null) return err;
        result = new MedicalRecord(existing == null ? 0 : existing.id(), ((Item) patient.getSelectedItem()).id(), null, null,
                ((Item) doctor.getSelectedItem()).id(), null, d, diagnosis.getText().trim(),
                treatment.getText().trim(), prescription.getText().trim());
        return null;
    }

    @Override
    protected void persist() throws Exception {
        dao.save(result);
    }
}
