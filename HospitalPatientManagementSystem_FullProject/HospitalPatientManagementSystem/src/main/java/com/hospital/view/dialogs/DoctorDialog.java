package com.hospital.view.dialogs;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;
import com.hospital.util.Validation;
import com.hospital.view.ui.FormDialog;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.awt.*;

public class DoctorDialog extends FormDialog {
    private static final String[] SPECIALIZATIONS = {
            "General Practice", "Internal Medicine", "Paediatrics", "Cardiology", "Obstetrics & Gynaecology",
            "Orthopaedics", "Dermatology", "Surgery", "Psychiatry", "Ophthalmology", "Dentistry"};
    private static final String[] AVAILABILITY = {
            "Mon – Fri, 08:00 – 16:00", "Mon – Sat", "Mon, Wed, Fri", "Tue, Thu", "Weekends", "On call"};

    private final DoctorDAO dao = new DoctorDAO();
    private final Doctor existing;
    private final JTextField name = UI.field("e.g. Dr. Fatmata Conteh");
    private final JComboBox<String> specialization = new JComboBox<>(SPECIALIZATIONS);
    private final JTextField phone = UI.field("+232 ...");
    private final JComboBox<String> availability = new JComboBox<>(AVAILABILITY);
    private Doctor result;

    public DoctorDialog(Component owner, Doctor existing) {
        super(owner, existing == null ? "Add doctor" : "Edit doctor",
                existing == null ? "Pick a specialization or type your own." : existing.getCode(),
                existing == null ? "Add doctor" : "Save changes");
        this.existing = existing;
        specialization.setEditable(true);
        availability.setEditable(true);
        addField("Full name", name);
        addFields("Specialization", specialization, "Phone number", phone);
        addField("Availability", availability);
        if (existing != null) {
            name.setText(existing.getFullName());
            specialization.setSelectedItem(existing.getSpecialization());
            phone.setText(existing.getPhone());
            availability.setSelectedItem(existing.getAvailability());
        }
    }

    @Override
    protected String validateForm() {
        String n = name.getText().trim(), ph = phone.getText().trim();
        String spec = String.valueOf(specialization.getEditor().getItem()).trim();
        String avail = String.valueOf(availability.getEditor().getItem()).trim();
        String err = Validation.required(n, "Full name");
        if (err == null) err = Validation.required(spec, "Specialization");
        if (err == null && !Validation.validPhone(ph)) err = "Enter a valid phone number";
        if (err == null) err = Validation.required(avail, "Availability");
        if (err != null) return err;
        result = new Doctor(existing == null ? 0 : existing.getId(), existing == null ? null : existing.getCode(), n, ph, spec, avail);
        return null;
    }

    @Override
    protected void persist() throws Exception {
        if (existing == null) dao.insert(result);
        else dao.update(result);
    }
}
