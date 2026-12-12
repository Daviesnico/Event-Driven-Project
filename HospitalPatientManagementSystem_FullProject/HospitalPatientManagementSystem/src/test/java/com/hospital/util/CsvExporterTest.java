package com.hospital.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvExporterTest {
    @Test void quotesValuesThatNeedIt(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("out.csv");
        CsvExporter.write(file, new String[]{"Name", "Note"},
                List.<Object[]>of(new Object[]{"Kamara, Aminata", "said \"hi\""}, new Object[]{"Plain", null}));
        String text = Files.readString(file, StandardCharsets.UTF_8);
        assertEquals("\uFEFFName,Note\r\n\"Kamara, Aminata\",\"said \"\"hi\"\"\"\r\nPlain,\r\n", text);
    }
}
