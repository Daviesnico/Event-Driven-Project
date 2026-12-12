package com.hospital.dao;

import com.hospital.model.User;
import com.hospital.util.DatabaseConnection;
import com.hospital.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

    public Optional<User> authenticate(String username, char[] password) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT id,username,password_hash,role,created_at FROM users WHERE username=?")) {
            p.setString(1, username);
            try (ResultSet r = p.executeQuery()) {
                if (r.next() && PasswordHasher.verify(password, r.getString("password_hash"))) {
                    return Optional.of(map(r));
                }
            }
        }
        return Optional.empty();
    }

    public List<User> findAll() throws SQLException {
        List<User> out = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT id,username,role,created_at FROM users ORDER BY username");
             ResultSet r = p.executeQuery()) {
            while (r.next()) out.add(map(r));
        }
        return out;
    }

    public void insert(String username, char[] password, String role) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("INSERT INTO users(username,password_hash,role) VALUES(?,?,?)")) {
            p.setString(1, username);
            p.setString(2, PasswordHasher.hash(password));
            p.setString(3, role);
            p.executeUpdate();
        }
    }

    public void changePassword(long id, char[] password) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("UPDATE users SET password_hash=? WHERE id=?")) {
            p.setString(1, PasswordHasher.hash(password));
            p.setLong(2, id);
            p.executeUpdate();
        }
    }

    public void delete(long id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("DELETE FROM users WHERE id=?")) {
            p.setLong(1, id);
            p.executeUpdate();
        }
    }

    private User map(ResultSet r) throws SQLException {
        Timestamp created = r.getTimestamp("created_at");
        return new User(r.getLong("id"), r.getString("username"), r.getString("role"),
                created == null ? null : created.toLocalDateTime());
    }
}
