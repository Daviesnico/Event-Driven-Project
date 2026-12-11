package com.hospital.dao;
import com.hospital.util.DatabaseConnection;
import java.sql.*;
public class AppointmentDAO {
 public void book(long patientId,long doctorId,Date date,Time time,String reason)throws SQLException{
  String sql="INSERT INTO appointments(patient_id,doctor_id,appointment_date,appointment_time,reason) VALUES(?,?,?,?,?)";
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement(sql)){
   p.setLong(1,patientId);p.setLong(2,doctorId);p.setDate(3,date);p.setTime(4,time);p.setString(5,reason);p.executeUpdate();
  }
 }
 public void cancel(long id)throws SQLException{
  try(Connection c=DatabaseConnection.getConnection();PreparedStatement p=c.prepareStatement("UPDATE appointments SET status='CANCELLED' WHERE id=?")){
   p.setLong(1,id);p.executeUpdate();
  }
 }
}
