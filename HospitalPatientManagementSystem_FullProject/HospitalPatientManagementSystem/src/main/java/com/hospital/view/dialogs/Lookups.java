package com.hospital.view.dialogs;

import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.view.ui.Item;

import javax.swing.*;
import java.sql.SQLException;
import java.util.List;

/** Patient and doctor choices for the booking and record dialogs. */
record Lookups(List<Item> patients, List<Item> doctors) {

    static Lookups load() throws SQLException {
        List<Item> patients = new PatientDAO().findAll("").stream()
                .map(p -> new Item(p.getId(), p.getFullName() + "  ·  " + p.getCode()))
                .sorted((a, b) -> a.label().compareToIgnoreCase(b.label())).toList();
        List<Item> doctors = new DoctorDAO().findAll("").stream()
                .map(d -> new Item(d.getId(), d.getFullName() + "  ·  " + d.getSpecialization())).toList();
        return new Lookups(patients, doctors);
    }

    static JComboBox<Item> combo(List<Item> items, long selectedId) {
        JComboBox<Item> box = new JComboBox<>(items.toArray(new Item[0]));
        box.setMaximumRowCount(12);
        for (Item item : items) if (item.id() == selectedId) box.setSelectedItem(item);
        return box;
    }
}
