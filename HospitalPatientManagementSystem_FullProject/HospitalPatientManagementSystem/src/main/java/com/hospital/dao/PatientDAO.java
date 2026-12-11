package com.hospital.dao;
import com.hospital.model.Patient;
import com.hospital.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class PatientDAO {
    public List<Patient> findAll(String query) throws SQLException {
        String sql = "SELECT * FROM patients WHERE patient_code LIKE ? OR full_name LIKE ? ORDER BY id DESC";
        List<Patient> rows = new ArrayList<>();
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)) {
            String q="%"+(query==null?"":query.trim())+"%"; p.setString(1,q); p.setString(2,q);
            try(ResultSet r=p.executeQuery()){while(r.next()) rows.add(map(r));}
        } return rows;
    }
    public void insert(Patient x) throws SQLException {
        String sql="INSERT INTO patients(patient_code,full_name,date_of_birth,sex,phone,address,registered_on) VALUES(?,?,?,?,?,?,?)";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            bind(p,x); p.executeUpdate();
        }
    }
    public void update(Patient x) throws SQLException {
        String sql="UPDATE patients SET full_name=?,date_of_birth=?,sex=?,phone=?,address=? WHERE id=?";
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement(sql)){
            p.setString(1,x.getFullName()); p.setDate(2,Date.valueOf(x.getDateOfBirth())); p.setString(3,x.getSex());
            p.setString(4,x.getPhone()); p.setString(5,x.getAddress()); p.setLong(6,x.getId()); p.executeUpdate();
        }
    }
    public void delete(long id) throws SQLException {
        try(Connection c=DatabaseConnection.getConnection(); PreparedStatement p=c.prepareStatement("DELETE FROM patients WHERE id=?")){
            p.setLong(1,id); p.executeUpdate();
        }
    }
    private void bind(PreparedStatement p,Patient x)throws SQLException{
        p.setString(1,x.getCode());p.setString(2,x.getFullName());p.setDate(3,Date.valueOf(x.getDateOfBirth()));
        p.setString(4,x.getSex());p.setString(5,x.getPhone());p.setString(6,x.getAddress());p.setDate(7,Date.valueOf(x.getRegisteredOn()));
    }
    private Patient map(ResultSet r)throws SQLException{
        return new Patient(r.getLong("id"),r.getString("patient_code"),r.getString("full_name"),
          r.getDate("date_of_birth").toLocalDate(),r.getString("sex"),r.getString("phone"),r.getString("address"),
          r.getDate("registered_on").toLocalDate());
    }
}
