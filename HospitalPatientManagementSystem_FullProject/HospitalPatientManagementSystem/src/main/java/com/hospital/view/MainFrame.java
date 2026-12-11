package com.hospital.view;

import com.hospital.dao.*;
import com.hospital.model.*;
import com.hospital.util.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MainFrame extends JFrame {
 private final PatientDAO patients=new PatientDAO(); private final DoctorDAO doctors=new DoctorDAO();
 private final DashboardDAO dashboard=new DashboardDAO(); private final AppointmentDAO appointments=new AppointmentDAO();
 private final CardLayout cards=new CardLayout(); private final JPanel content=new JPanel(cards);
 private JLabel patientCount,doctorCount,appointmentCount, dbStatus;
 private JTable patientTable,doctorTable; private DefaultTableModel patientModel,doctorModel;
 private JTextField pName,pDob,pPhone,pAddress,pSearch,dName,dSpec,dPhone,dAvail,dSearch;
 private JComboBox<String> pSex;
 private Long selectedPatient=null;
 public MainFrame(){
  setTitle("Hospital Patient Management System");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1100,700);
  setMinimumSize(new Dimension(900,600));setLocationRelativeTo(null);
  JPanel root=new JPanel(new BorderLayout());root.add(sidebar(),BorderLayout.WEST);root.add(content,BorderLayout.CENTER);
  content.add(dashboardPage(),"Dashboard");content.add(patientPage(),"Patients");content.add(doctorPage(),"Doctors");content.add(appointmentPage(),"Appointments");content.add(infoPage(),"Medical Records");content.add(infoPage(),"Reports");content.add(infoPage(),"Settings");
  setContentPane(root);refreshDashboard();loadPatients("");loadDoctors("");
 }
 private JPanel sidebar(){
  JPanel p=new JPanel();p.setBackground(new Color(27,54,85));p.setPreferredSize(new Dimension(205,0));p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
  JLabel title=new JLabel("  HOSPITAL ADMIN");title.setForeground(Color.WHITE);title.setFont(new Font("Tahoma",Font.BOLD,17));title.setBorder(BorderFactory.createEmptyBorder(24,8,25,5));p.add(title);
  for(String item:new String[]{"Dashboard","Patients","Doctors","Appointments","Medical Records","Reports","Settings"}){
   JButton b=new JButton(item);b.setAlignmentX(Component.CENTER_ALIGNMENT);b.setMaximumSize(new Dimension(190,42));b.setForeground(Color.WHITE);b.setBackground(new Color(40,75,112));b.setFocusPainted(false);
   b.addActionListener(e->{cards.show(content,item);if(item.equals("Dashboard"))refreshDashboard();});p.add(b);p.add(Box.createVerticalStrut(7));
  }
  JButton logout=new JButton("Exit");logout.addActionListener(e->dispose());p.add(Box.createVerticalGlue());p.add(logout);p.add(Box.createVerticalStrut(20));return p;
 }
 private JPanel dashboardPage(){
  JPanel p=new JPanel(new BorderLayout(15,15));p.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));
  JLabel h=new JLabel("Dashboard");h.setFont(new Font("Tahoma",Font.BOLD,26));p.add(h,BorderLayout.NORTH);
  JPanel cards=new JPanel(new GridLayout(1,3,15,15));patientCount=new JLabel("0",SwingConstants.CENTER);doctorCount=new JLabel("0",SwingConstants.CENTER);appointmentCount=new JLabel("0",SwingConstants.CENTER);
  cards.add(statCard("Registered Patients",patientCount));cards.add(statCard("Doctors",doctorCount));cards.add(statCard("Appointments",appointmentCount));p.add(cards,BorderLayout.CENTER);
  dbStatus=new JLabel("Database status: checking...");p.add(dbStatus,BorderLayout.SOUTH);return p;
 }
 private JPanel statCard(String title,JLabel value){
  JPanel p=new JPanel(new GridLayout(2,1));p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210,220,230)),BorderFactory.createEmptyBorder(20,10,20,10)));
  JLabel t=new JLabel(title,SwingConstants.CENTER);t.setForeground(new Color(70,85,100));value.setFont(new Font("Tahoma",Font.BOLD,34));value.setForeground(new Color(30,100,160));p.add(t);p.add(value);return p;
 }
 private JPanel patientPage(){
  JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
  JLabel h=new JLabel("Patient Management");h.setFont(new Font("Tahoma",Font.BOLD,22));p.add(h,BorderLayout.NORTH);
  JPanel form=new JPanel(new GridLayout(0,2,8,8));
  pName=new JTextField();pDob=new JTextField("YYYY-MM-DD");pSex=new JComboBox<>(new String[]{"Female","Male","Other"});pPhone=new JTextField();pAddress=new JTextField();
  form.add(new JLabel("Full name"));form.add(pName);form.add(new JLabel("Date of birth"));form.add(pDob);form.add(new JLabel("Sex"));form.add(pSex);form.add(new JLabel("Phone"));form.add(pPhone);form.add(new JLabel("Address"));form.add(pAddress);
  JButton save=new JButton("Register / Update");JButton clear=new JButton("Clear");JButton delete=new JButton("Delete selected");
  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.add(save);actions.add(clear);actions.add(delete);
  JPanel top=new JPanel(new BorderLayout());top.add(form,BorderLayout.CENTER);top.add(actions,BorderLayout.SOUTH);
  pSearch=new JTextField();pSearch.setToolTipText("Search by patient name or ID");JPanel search=new JPanel(new BorderLayout(5,5));search.add(new JLabel("Search"),BorderLayout.WEST);search.add(pSearch);
  patientModel=new DefaultTableModel(new String[]{"ID","Patient Code","Full Name","Date of Birth","Sex","Phone","Address"},0){public boolean isCellEditable(int r,int c){return false;}};
  patientTable=new JTable(patientModel);patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);patientTable.setAutoCreateRowSorter(true);
  JPanel center=new JPanel(new BorderLayout(5,5));center.add(search,BorderLayout.NORTH);center.add(new JScrollPane(patientTable));
  JPanel all=new JPanel(new BorderLayout(10,10));all.add(top,BorderLayout.NORTH);all.add(center,BorderLayout.CENTER);p.add(all);
  save.addActionListener(e->savePatient());clear.addActionListener(e->clearPatient());delete.addActionListener(e->deletePatient());
  patientTable.addMouseListener(new java.awt.event.MouseAdapter(){@Override public void mouseClicked(java.awt.event.MouseEvent e){int row=patientTable.getSelectedRow();if(row>=0){int m=patientTable.convertRowIndexToModel(row);selectedPatient=((Number)patientModel.getValueAt(m,0)).longValue();pName.setText(""+patientModel.getValueAt(m,2));pDob.setText(""+patientModel.getValueAt(m,3));pSex.setSelectedItem(patientModel.getValueAt(m,4));pPhone.setText(""+patientModel.getValueAt(m,5));pAddress.setText(""+patientModel.getValueAt(m,6));}}});
  pSearch.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){loadPatients(pSearch.getText());}public void removeUpdate(DocumentEvent e){loadPatients(pSearch.getText());}public void changedUpdate(DocumentEvent e){loadPatients(pSearch.getText());}});
  return p;
 }
 private JPanel doctorPage(){
  JPanel p=new JPanel(new BorderLayout(10,10));p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));JLabel h=new JLabel("Doctor Management");h.setFont(new Font("Tahoma",Font.BOLD,22));p.add(h,BorderLayout.NORTH);
  JPanel form=new JPanel(new GridLayout(0,2,8,8));dName=new JTextField();dSpec=new JTextField();dPhone=new JTextField();dAvail=new JTextField("Weekdays by appointment");
  form.add(new JLabel("Full name"));form.add(dName);form.add(new JLabel("Specialization"));form.add(dSpec);form.add(new JLabel("Phone"));form.add(dPhone);form.add(new JLabel("Availability"));form.add(dAvail);
  JButton add=new JButton("Register Doctor");add.addActionListener(e->saveDoctor());JPanel north=new JPanel(new BorderLayout());north.add(form);north.add(add,BorderLayout.SOUTH);
  dSearch=new JTextField();JPanel sr=new JPanel(new BorderLayout());sr.add(new JLabel("Search"),BorderLayout.WEST);sr.add(dSearch);
  doctorModel=new DefaultTableModel(new String[]{"ID","Doctor Code","Name","Specialization","Phone","Availability"},0){public boolean isCellEditable(int r,int c){return false;}};
  doctorTable=new JTable(doctorModel);doctorTable.setAutoCreateRowSorter(true);JPanel c=new JPanel(new BorderLayout(5,5));c.add(sr,BorderLayout.NORTH);c.add(new JScrollPane(doctorTable));
  p.add(north,BorderLayout.CENTER);p.add(c,BorderLayout.SOUTH);p.setPreferredSize(new Dimension(800,600));
  dSearch.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){loadDoctors(dSearch.getText());}public void removeUpdate(DocumentEvent e){loadDoctors(dSearch.getText());}public void changedUpdate(DocumentEvent e){loadDoctors(dSearch.getText());}});
  return p;
 }
 private JPanel appointmentPage(){
  JPanel p=new JPanel(new BorderLayout());p.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));
  p.add(new JLabel("<html><h2>Appointments</h2><p>Booking and cancellation are supported by the database DAO.<br>Use the documented SQL workflow until the full booking form is added.</p></html>"),BorderLayout.NORTH);return p;
 }
 private JPanel infoPage(){JPanel p=new JPanel(new BorderLayout());p.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));p.add(new JLabel("This module is reserved for the next implementation iteration.",SwingConstants.CENTER));return p;}
 private void refreshDashboard(){
  new SwingWorker<int[],Void>(){protected int[] doInBackground()throws Exception{return new int[]{dashboard.count("patients"),dashboard.count("doctors"),dashboard.count("appointments")};}
   protected void done(){try{int[] a=get();patientCount.setText(""+a[0]);doctorCount.setText(""+a[1]);appointmentCount.setText(""+a[2]);dbStatus.setText("Database status: Connected");}catch(Exception ex){dbStatus.setText("Database status: Not connected — check DB settings");}}
  }.execute();
 }
 private void loadPatients(String q){
  if(patientModel==null)return;new SwingWorker<List<Patient>,Void>(){protected List<Patient> doInBackground()throws Exception{return patients.findAll(q);}
   protected void done(){try{patientModel.setRowCount(0);for(Patient x:get())patientModel.addRow(new Object[]{x.getId(),x.getCode(),x.getFullName(),x.getDateOfBirth(),x.getSex(),x.getPhone(),x.getAddress()});}catch(Exception ex){showError(ex);}}
  }.execute();
 }
 private void loadDoctors(String q){
  if(doctorModel==null)return;new SwingWorker<List<Doctor>,Void>(){protected List<Doctor> doInBackground()throws Exception{return doctors.findAll(q);}
   protected void done(){try{doctorModel.setRowCount(0);for(Doctor x:get())doctorModel.addRow(new Object[]{x.getId(),x.getCode(),x.getFullName(),x.getSpecialization(),x.getPhone(),x.getAvailability()});}catch(Exception ex){showError(ex);}}
  }.execute();
 }
 private void savePatient(){
  try{
   String n=pName.getText().trim(),dob=pDob.getText().trim(),phone=pPhone.getText().trim(),addr=pAddress.getText().trim();
   String err=Validation.required(n,"Full name");if(err==null)err=Validation.required(addr,"Address");if(err==null&&!Validation.validPhone(phone))err="Enter a valid phone number";if(err==null&&!Validation.validDate(dob))err="Date must use YYYY-MM-DD";
   if(err!=null){JOptionPane.showMessageDialog(this,err,"Validation",JOptionPane.WARNING_MESSAGE);return;}
   Patient x=new Patient(selectedPatient==null?0:selectedPatient,selectedPatient==null?"PAT-"+System.currentTimeMillis():"",n,LocalDate.parse(dob),(String)pSex.getSelectedItem(),phone,addr,LocalDate.now());
   new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{if(selectedPatient==null)patients.insert(x);else patients.update(x);return null;}
    protected void done(){try{get();clearPatient();loadPatients(pSearch.getText());refreshDashboard();JOptionPane.showMessageDialog(MainFrame.this,"Patient saved successfully.");}catch(Exception ex){showError(ex);}}}.execute();
  }catch(Exception ex){showError(ex);}
 }
 private void deletePatient(){
  if(selectedPatient==null){JOptionPane.showMessageDialog(this,"Select a patient first.");return;}
  if(JOptionPane.showConfirmDialog(this,"Delete selected patient? This may be blocked if linked records exist.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
  long id=selectedPatient;new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{patients.delete(id);return null;}protected void done(){try{get();clearPatient();loadPatients("");refreshDashboard();}catch(Exception ex){showError(ex);}}}.execute();
 }
 private void saveDoctor(){
  String n=dName.getText().trim(),s=dSpec.getText().trim(),ph=dPhone.getText().trim(),av=dAvail.getText().trim();
  if(n.isEmpty()||s.isEmpty()||!Validation.validPhone(ph)||av.isEmpty()){JOptionPane.showMessageDialog(this,"Complete all fields and enter a valid phone number.");return;}
  Doctor d=new Doctor(0,"DOC-"+System.currentTimeMillis(),n,ph,s,av);
  new SwingWorker<Void,Void>(){protected Void doInBackground()throws Exception{doctors.insert(d);return null;}protected void done(){try{get();loadDoctors("");refreshDashboard();dName.setText("");dSpec.setText("");dPhone.setText("");}catch(Exception ex){showError(ex);}}}.execute();
 }
 private void clearPatient(){selectedPatient=null;pName.setText("");pDob.setText("");pPhone.setText("");pAddress.setText("");pSex.setSelectedIndex(0);}
 private void showError(Exception ex){Throwable t=ex;while(t.getCause()!=null)t=t.getCause();JOptionPane.showMessageDialog(this,t.getMessage(),"Application error",JOptionPane.ERROR_MESSAGE);}
}
