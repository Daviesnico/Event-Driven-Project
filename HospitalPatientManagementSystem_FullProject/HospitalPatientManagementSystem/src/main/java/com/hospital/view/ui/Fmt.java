package com.hospital.view.ui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Display formats for dates and times. */
public final class Fmt {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("EEE d");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private Fmt() { }

    public static String date(LocalDate d) { return d == null ? "" : DATE.format(d); }
    public static String longDate(LocalDate d) { return d == null ? "" : LONG_DATE.format(d); }
    public static String day(LocalDate d) { return d == null ? "" : DAY.format(d); }
    public static String time(LocalTime t) { return t == null ? "" : TIME.format(t); }

    /** "Today", "Tomorrow" or a short date. */
    public static String relativeDay(LocalDate d) {
        LocalDate today = LocalDate.now();
        if (d.equals(today)) return "Today";
        if (d.equals(today.plusDays(1))) return "Tomorrow";
        if (d.equals(today.minusDays(1))) return "Yesterday";
        return date(d);
    }
}
