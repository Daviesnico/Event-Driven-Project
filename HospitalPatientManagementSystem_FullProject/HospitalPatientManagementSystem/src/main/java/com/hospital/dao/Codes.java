package com.hospital.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Generates readable sequential codes such as PAT-00017 or DOC-0004. */
final class Codes {
    private Codes() { }

    static String next(Connection c, String table, String column, String pattern) throws SQLException {
        long n;
        try (Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            r.next();
            n = r.getLong(1) + 1;
        }
        try (PreparedStatement p = c.prepareStatement("SELECT 1 FROM " + table + " WHERE " + column + "=?")) {
            while (true) {
                String code = String.format(pattern, n);
                p.setString(1, code);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) return code;
                }
                n++;
            }
        }
    }
}
