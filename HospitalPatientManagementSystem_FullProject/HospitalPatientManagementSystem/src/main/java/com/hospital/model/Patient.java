package com.hospital.model;
import java.time.LocalDate;
public class Patient extends Person {
    private LocalDate dateOfBirth, registeredOn;
    private String sex, address;
    public Patient(long id, String code, String name, LocalDate dob, String sex, String phone, String address, LocalDate registeredOn) {
        super(id, code, name, phone); this.dateOfBirth=dob; this.sex=sex; this.address=address; this.registeredOn=registeredOn;
    }
    @Override public String getPersonType() { return "Patient"; }
    public LocalDate getDateOfBirth(){return dateOfBirth;} public String getSex(){return sex;}
    public String getAddress(){return address;} public LocalDate getRegisteredOn(){return registeredOn;}
}
