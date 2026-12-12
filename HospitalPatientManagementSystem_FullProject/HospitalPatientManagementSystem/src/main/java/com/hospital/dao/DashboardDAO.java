package com.hospital.dao;

import com.hospital.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DashboardDAO {
    public int count(String table) throws SQLException {
        if (!table.matches("patients|doctors|appointments|medical_records|users")) {
            throw new IllegalArgumentException("Unsupported table");
        }
        try (Connection c = DatabaseConnection.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
            r.next();
            return r.getInt(1);
        }
    }
}
