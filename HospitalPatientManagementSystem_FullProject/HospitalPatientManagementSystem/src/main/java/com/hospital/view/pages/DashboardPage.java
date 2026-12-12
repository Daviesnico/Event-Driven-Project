package com.hospital.view.pages;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DashboardDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Appointment;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.util.Session;
import com.hospital.view.ui.BarChart;
import com.hospital.view.ui.Card;
import com.hospital.view.ui.DataTable;
import com.hospital.view.ui.Fmt;
import com.hospital.view.ui.Icons;
import com.hospital.view.ui.StatCard;
import com.hospital.view.ui.StatusBreakdown;
import com.hospital.view.ui.Theme;
import com.hospital.view.ui.UI;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class DashboardPage extends JPanel implements Page {
    private static final int DAYS = 7;

    private final AppointmentDAO appointments = new AppointmentDAO();
    private final StatCard patients = new StatCard("Total patients", "patients", Theme.TINTS[0]);
    private final StatCard doctors = new StatCard("Doctors", "doctors", Theme.TINTS[1]);
    private final StatCard today = new StatCard("Today's appointments", "calendar", Theme.TINTS[2]);
    private final StatCard records = new StatCard("Medical records", "records", Theme.TINTS[3]);
    private final BarChart chart = new BarChart();
    private final StatusBreakdown breakdown = new StatusBreakdown();
    private final DataTable upcoming = new DataTable("When", "Patient", "Doctor", "Status");
    private final JPanel recent = new JPanel();
    private Card statusCard;

    private record Data(int patients, int doctors, int specialties, int today, int todayOpen, int records,
                        int[] perDay, Map<String, Integer> status, List<Appointment> upcoming, List<Patient> recent) { }

    public DashboardPage(Consumer<String> navigate) {
        super(new BorderLayout());
        setOpaque(false);
        JPanel grid = UI.transparent(new GridBagLayout());
        add(UI.fitScroll(grid), BorderLayout.CENTER);

        JPanel stats = UI.transparent(new GridLayout(1, 4, 16, 0));
        stats.add(patients);
        stats.add(doctors);
        stats.add(today);
        stats.add(records);

        Card chartCard = Card.titled("Appointments · next 7 days", null, chart);
        chartCard.setToolTipText("Booked and completed visits per day. Hover a bar for details.");
        statusCard = Card.titled("Status overview", "All appointments", breakdown);
        chartCard.setPreferredSize(new Dimension(600, 224));
        statusCard.setPreferredSize(new Dimension(300, 224));

        upcoming.useAvatarColumn(1);
        upcoming.useStatusColumn(3);
        upcoming.setWidths(130, 200, 190, 120);
        upcoming.setEmptyText("No upcoming appointments");
        upcoming.getTableHeader().setResizingAllowed(false);
        JButton allAppointments = linkButton("View all", () -> navigate.accept("appointments"));
        Card upcomingCard = Card.titled("Upcoming appointments", null, UI.scroll(upcoming), allAppointments);

        recent.setLayout(new BoxLayout(recent, BoxLayout.Y_AXIS));
        JButton allPatients = linkButton("View all", () -> navigate.accept("patients"));
        Card recentCard = Card.titled("Recently registered", null, UI.scroll(recent), allPatients);
        recent.setOpaque(true);
        recent.setBackground(Theme.card());
        // Small preferred heights let these cards take whatever room is left, instead of squeezing the charts.
        upcomingCard.setPreferredSize(new Dimension(600, 196));
        recentCard.setPreferredSize(new Dimension(300, 196));

        grid.add(stats, gbc(0, 0, 2, 1, 0, new Insets(0, 0, 16, 0)));
        grid.add(chartCard, gbc(0, 1, 1, 0.66, 0, new Insets(0, 0, 16, 16)));
        grid.add(statusCard, gbc(1, 1, 1, 0.34, 0, new Insets(0, 0, 16, 0)));
        grid.add(upcomingCard, gbc(0, 2, 1, 0.66, 1, new Insets(0, 0, 0, 16)));
        grid.add(recentCard, gbc(1, 2, 1, 0.34, 1, new Insets(0, 0, 0, 0)));
    }

    private static GridBagConstraints gbc(int x, int y, int w, double wx, double wy, Insets insets) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = w;
        c.weightx = wx;
        c.weighty = wy;
        c.fill = GridBagConstraints.BOTH;
        c.insets = insets;
        return c;
    }

    private static JButton linkButton(String text, Runnable action) {
        JButton b = new JButton(text);
        b.putClientProperty("JButton.buttonType", "borderless");
        b.setForeground(Theme.series());
        b.setFont(Theme.font(Font.BOLD, 12.5f));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> action.run());
        return b;
    }

    @Override public String title() { return "Dashboard"; }

    @Override
    public String subtitle() {
        int hour = LocalTime.now().getHour();
        String greeting = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        String name = Session.user() == null ? "" : ", " + Session.user().username();
        return greeting + name + ". Here's the hospital at a glance.";
    }

    @Override
    public void refresh() {
        LocalDate start = LocalDate.now();
        UI.async(this, () -> {
            DashboardDAO counts = new DashboardDAO();
            List<Doctor> allDoctors = new DoctorDAO().findAll("");
            int specialties = (int) allDoctors.stream().map(Doctor::getSpecialization).distinct().count();
            return new Data(counts.count("patients"), allDoctors.size(), specialties,
                    appointments.countOn(start),
                    appointments.find("", Appointment.BOOKED, AppointmentDAO.Range.TODAY).size(),
                    counts.count("medical_records"), appointments.countPerDay(start, DAYS), appointments.countByStatus(),
                    appointments.upcoming(8), new PatientDAO().recent(5));
        }, this::show);
    }

    private void show(Data d) {
        patients.setValue(String.valueOf(d.patients()));
        patients.setNote("Registered in total");
        doctors.setValue(String.valueOf(d.doctors()));
        doctors.setNote("Across " + d.specialties() + (d.specialties() == 1 ? " specialty" : " specialties"));
        today.setValue(String.valueOf(d.today()));
        today.setNote(d.todayOpen() + " still to be seen");
        records.setValue(String.valueOf(d.records()));
        records.setNote("Clinical notes on file");

        LocalDate start = LocalDate.now();
        String[] labels = new String[DAYS];
        String[] tips = new String[DAYS];
        DateTimeFormatter tipFormat = DateTimeFormatter.ofPattern("EEEE d MMM");
        for (int i = 0; i < DAYS; i++) {
            LocalDate day = start.plusDays(i);
            labels[i] = i == 0 ? "Today" : Fmt.day(day);
            int n = d.perDay()[i];
            tips[i] = tipFormat.format(day) + ": " + n + (n == 1 ? " appointment" : " appointments");
        }
        chart.setData(labels, d.perDay(), tips);
        breakdown.setData(d.status());
        int total = d.status().values().stream().mapToInt(Integer::intValue).sum();
        statusCard.setSubtitle(total + (total == 1 ? " appointment" : " appointments") + " to date");

        upcoming.model().setRowCount(0);
        for (Appointment a : d.upcoming()) {
            upcoming.model().addRow(new Object[]{Fmt.relativeDay(a.date()) + " · " + Fmt.time(a.time()),
                    a.patientName(), a.doctorName(), a.status()});
        }

        recent.removeAll();
        for (Patient p : d.recent()) {
            recent.add(recentRow(p));
            recent.add(Box.createVerticalStrut(10));
        }
        if (d.recent().isEmpty()) recent.add(UI.muted("No patients registered yet"));
        recent.revalidate();
        recent.repaint();
    }

    private JComponent recentRow(Patient p) {
        JPanel row = UI.transparent(new BorderLayout(12, 0));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        row.add(new JLabel(Icons.avatar(p.getFullName(), 34)), BorderLayout.WEST);
        JPanel text = UI.transparent(new GridLayout(2, 1));
        JLabel name = UI.text(p.getFullName());
        name.setFont(Theme.font(Font.BOLD, 13));
        text.add(name);
        long days = ChronoUnit.DAYS.between(p.getRegisteredOn(), LocalDate.now());
        String when = days == 0 ? "today" : days == 1 ? "yesterday" : days + " days ago";
        text.add(UI.muted(p.getCode() + "  ·  registered " + when));
        row.add(text, BorderLayout.CENTER);
        return row;
    }
}
