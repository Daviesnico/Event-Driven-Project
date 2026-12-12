package com.hospital.util;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Writes simple CSV files that open cleanly in Excel. */
public final class CsvExporter {
    private CsvExporter() { }

    public static void write(Path file, String[] headers, List<Object[]> rows) throws IOException {
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write('\uFEFF'); // byte-order mark so Excel detects UTF-8
            writeLine(w, headers);
            for (Object[] row : rows) writeLine(w, row);
        }
    }

    private static void writeLine(Writer w, Object[] values) throws IOException {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) line.append(',');
            String v = values[i] == null ? "" : values[i].toString();
            if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
                v = "\"" + v.replace("\"", "\"\"") + "\"";
            }
            line.append(v);
        }
        line.append("\r\n");
        w.write(line.toString());
    }
}
