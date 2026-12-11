package com.hospital.dao;
import com.hospital.model.Doctor;
import com.hospital.util.DatabaseConnection;
import java.sql.*;
import java.util.*;
public class DoctorDAO {
 public List<Doctor> findAll(String q)throws SQLException{
  List<Doctor> out=new ArrayList<>(); String s="SELECT * FROM doctors WHERE doctor_code LIKE ? OR full_name LIKE ? ORDER BY id DESC";
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(s)){
   String v="%"+(q==null?"":q.trim())+"%";p.setString(1,v);p.setString(2,v);
   try(ResultSet r=p.executeQuery()){while(r.next())out.add(new Doctor(r.getLong("id"),r.getString("doctor_code"),r.getString("full_name"),r.getString("phone"),r.getString("specialization"),r.getString("availability")));}
  }return out;
 }
 public void insert(Doctor d)throws SQLException{
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO doctors(doctor_code,full_name,specialization,phone,availability) VALUES(?,?,?,?,?)")){
   p.setString(1,d.getCode());p.setString(2,d.getFullName());p.setString(3,d.getSpecialization());p.setString(4,d.getPhone());p.setString(5,d.getAvailability());p.executeUpdate();
  }
 }
}
