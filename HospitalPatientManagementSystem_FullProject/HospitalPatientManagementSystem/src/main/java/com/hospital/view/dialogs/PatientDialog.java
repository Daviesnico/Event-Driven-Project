package com.hospital.view.dialogs;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;
import com.hospital.util.Validation;
import com.hospital.view.ui.DateField;
import com.hospital.view.ui.FormDialog;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class PatientDialog extends FormDialog {
    private final PatientDAO dao = new PatientDAO();
    private final Patient existing;
    private final JTextField name = UI.field("e.g. Aminata Kamara");
    private final DateField dob = new DateField(LocalDate.now().minusYears(30));
    private final JComboBox<String> sex = new JComboBox<>(new String[]{"Female", "Male", "Other"});
    private final JTextField phone = UI.field("+232 ...");
    private final JTextField address = UI.field("Street, town");
    private Patient result;

    public PatientDialog(Component owner, Patient existing) {
        super(owner, existing == null ? "Register patient" : "Edit patient",
                existing == null ? "A patient number is assigned automatically." : existing.getCode(),
                existing == null ? "Register" : "Save changes");
        this.existing = existing;
        addField("Full name", name);
        addFields("Date of birth", dob, "Sex", sex);
        addField("Phone number", phone);
        addField("Address", address);
        if (existing != null) {
            name.setText(existing.getFullName());
            dob.setDate(existing.getDateOfBirth());
            sex.setSelectedItem(existing.getSex());
            phone.setText(existing.getPhone());
            address.setText(existing.getAddress());
        }
    }

    @Override
    protected String validateForm() {
        String n = name.getText().trim(), ph = phone.getText().trim(), addr = address.getText().trim();
        LocalDate birth = dob.getDate();
        String err = Validation.required(n, "Full name");
        if (err != null) return err;
        if (birth.isAfter(LocalDate.now())) return "Date of birth can't be in the future";
        if (birth.isBefore(LocalDate.now().minusYears(130))) return "Check the date of birth";
        if (!Validation.validPhone(ph)) return "Enter a valid phone number (digits, spaces, + - ( ) only)";
        err = Validation.required(addr, "Address");
        if (err != null) return err;
        result = existing == null
                ? new Patient(0, null, n, birth, (String) sex.getSelectedItem(), ph, addr, LocalDate.now())
                : new Patient(existing.getId(), existing.getCode(), n, birth, (String) sex.getSelectedItem(), ph, addr, existing.getRegisteredOn());
        return null;
    }

    @Override
    protected void persist() throws Exception {
        if (existing == null) dao.insert(result);
        else dao.update(result);
    }
}
