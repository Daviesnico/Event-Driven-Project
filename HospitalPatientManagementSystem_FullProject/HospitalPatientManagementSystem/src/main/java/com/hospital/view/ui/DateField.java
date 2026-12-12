package com.hospital.view.ui;

import javax.swing.*;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** A date spinner (yyyy-MM-dd) that works with {@link LocalDate}. */
public class DateField extends JSpinner {

    public DateField(LocalDate initial) {
        super(new SpinnerDateModel());
        JSpinner.DateEditor editor = new JSpinner.DateEditor(this, "yyyy-MM-dd");
        setEditor(editor);
        editor.getTextField().setColumns(10);
        setDate(initial);
    }

    public LocalDate getDate() {
        try {
            commitEdit();
        } catch (ParseException ignored) {
            // keep the last valid value
        }
        return ((Date) getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public void setDate(LocalDate date) {
        setValue(Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }
}
