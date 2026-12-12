package com.hospital.view.pages;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.MedicalRecordDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Appointment;
import com.hospital.model.DoctorWorkload;
import com.hospital.model.MedicalRecord;
import com.hospital.model.Patient;
import com.hospital.util.CsvExporter;
import com.hospital.util.Session;
import com.hospital.view.ui.Card;
import com.hospital.view.ui.DataTable;
import com.hospital.view.ui.StatCard;
import com.hospital.view.ui.StatusBreakdown;
import com.hospital.view.ui.Theme;
import com.hospital.view.ui.Toast;
import com.hospital.view.ui.UI;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.print.PrinterException;
import java.io.File;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

public class ReportsPage extends JPanel implements Page {
    private final AppointmentDAO appointments = new AppointmentDAO();
    private final StatCard total = new StatCard("Total appointments", "calendar", Theme.TINTS[0]);
    private final StatCard completion = new StatCard("Completion rate", "check", Theme.TINTS[1]);
    private final StatCard cancellation = new StatCard("Cancellation rate", "x", Theme.TINTS[2]);
    private final StatCard busiest = new StatCard("Busiest doctor", "doctors", Theme.TINTS[3]);
    private final DataTable workload = new DataTable("Doctor", "Total", "Upcoming", "Completed", "Cancelled");
    private final StatusBreakdown breakdown = new StatusBreakdown();

    private record Data(List<DoctorWorkload> workload, Map<String, Integer> status) { }

    public ReportsPage() {
        super(new BorderLayout());
        setOpaque(false);
        JPanel grid = UI.transparent(new GridBagLayout());
        add(UI.fitScroll(grid), BorderLayout.CENTER);

        JPanel stats = UI.transparent(new GridLayout(1, 4, 16, 0));
        stats.add(total);
        stats.add(completion);
        stats.add(cancellation);
        stats.add(busiest);

        workload.useAvatarColumn(0);
        workload.setWidths(240, 70, 90, 90, 90);
        workload.setEmptyText("No doctors registered yet");
        JButton print = UI.secondary("Print", "print");
        print.addActionListener(e -> print());
        Card workloadCard = Card.titled("Doctor workload", "Appointments handled by each doctor", UI.scroll(workload), print);

        Card statusCard = Card.titled("Appointment outcomes", null, breakdown);

        JPanel exports = UI.transparent(new GridLayout(0, 1, 0, 8));
        exports.add(exportButton("Patients", "patients", () -> exportPatients()));
        exports.add(exportButton("Appointments", "calendar", () -> exportAppointments()));
        if (Session.canViewRecords()) exports.add(exportButton("Medical records", "records", () -> exportRecords()));
        Card exportCard = Card.titled("Export to Excel", "Saves a CSV file you can open in Excel", exports);

        JPanel side = UI.transparent(new BorderLayout(0, 16));
        side.add(statusCard, BorderLayout.CENTER);
        side.add(exportCard, BorderLayout.SOUTH);

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2; c.weightx = 1; c.insets = new Insets(0, 0, 16, 0);
        grid.add(stats, c);
        c.gridy = 1; c.gridwidth = 1; c.weightx = 0.66; c.weighty = 1; c.insets = new Insets(0, 0, 0, 16);
        grid.add(workloadCard, c);
        c.gridx = 1; c.weightx = 0.34; c.insets = new Insets(0, 0, 0, 0);
        side.setPreferredSize(new Dimension(300, side.getPreferredSize().height));
        workloadCard.setPreferredSize(new Dimension(500, side.getPreferredSize().height));
        grid.add(side, c);
    }

    @Override public String title() { return "Reports"; }
    @Override public String subtitle() { return "Activity summaries, doctor workload and data exports"; }

    @Override
    public void refresh() {
        UI.async(this, () -> new Data(appointments.workload(), appointments.countByStatus()), this::show);
    }

    private void show(Data d) {
        int booked = d.status().getOrDefault(Appointment.BOOKED, 0);
        int done = d.status().getOrDefault(Appointment.COMPLETED, 0);
        int cancelled = d.status().getOrDefault(Appointment.CANCELLED, 0);
        int all = booked + done + cancelled;
        int closed = done + cancelled;
        total.setValue(String.valueOf(all));
        total.setNote(booked + " still booked");
        completion.setValue(closed == 0 ? "–" : Math.round(100f * done / closed) + "%");
        completion.setNote("of finished visits");
        cancellation.setValue(all == 0 ? "–" : Math.round(100f * cancelled / all) + "%");
        cancellation.setNote(cancelled + " cancelled");
        DoctorWorkload top = d.workload().isEmpty() ? null : d.workload().get(0);
        busiest.setValue(top == null || top.total() == 0 ? "–" : String.valueOf(top.total()));
        busiest.setNote(top == null || top.total() == 0 ? "No appointments yet" : top.doctorName());

        workload.model().setRowCount(0);
        for (DoctorWorkload w : d.workload()) {
            workload.model().addRow(new Object[]{w.doctorName(), w.total(), w.upcoming(), w.completed(), w.cancelled()});
        }
        breakdown.setData(d.status());
    }

    private JButton exportButton(String text, String icon, Runnable action) {
        JButton b = UI.secondary(text, icon);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void exportPatients() {
        export("patients", new String[]{"Patient no.", "Full name", "Date of birth", "Age", "Sex", "Phone", "Address", "Registered on"}, () -> {
            List<Patient> list = new PatientDAO().findAll("");
            return list.stream().map(p -> new Object[]{p.getCode(), p.getFullName(), p.getDateOfBirth(), p.getAge(), p.getSex(),
                    p.getPhone(), p.getAddress(), p.getRegisteredOn()}).toList();
        });
    }

    private void exportAppointments() {
        export("appointments", new String[]{"Date", "Time", "Patient no.", "Patient", "Doctor", "Specialization", "Reason", "Status"}, () -> {
            List<Appointment> list = appointments.find("", null, AppointmentDAO.Range.ALL);
            return list.stream().map(a -> new Object[]{a.date(), a.time(), a.patientCode(), a.patientName(), a.doctorName(),
                    a.specialization(), a.reason(), Theme.statusLabel(a.status())}).toList();
        });
    }

    private void exportRecords() {
        export("medical-records", new String[]{"Visit date", "Patient no.", "Patient", "Doctor", "Diagnosis", "Treatment notes", "Prescription"}, () -> {
            List<MedicalRecord> list = new MedicalRecordDAO().find("");
            return list.stream().map(r -> new Object[]{r.visitDate(), r.patientCode(), r.patientName(), r.doctorName(),
                    r.diagnosis(), r.treatmentNotes(), r.prescription()}).toList();
        });
    }

    private void export(String name, String[] headers, Callable<List<Object[]>> rows) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export " + name);
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        chooser.setSelectedFile(new File(name + "-" + LocalDate.now() + ".csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File chosen = chooser.getSelectedFile();
        File file = chosen.getName().toLowerCase().endsWith(".csv") ? chosen : new File(chosen.getPath() + ".csv");
        UI.async(this, () -> {
            List<Object[]> data = rows.call();
            CsvExporter.write(file.toPath(), headers, data);
            return data.size();
        }, n -> Toast.success(this, "Exported " + n + " rows to " + file.getName()));
    }

    private void print() {
        try {
            workload.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat("Doctor workload — " + LocalDate.now()),
                    new MessageFormat("Page {0}"));
        } catch (PrinterException ex) {
            UI.error(this, ex);
        }
    }
}
