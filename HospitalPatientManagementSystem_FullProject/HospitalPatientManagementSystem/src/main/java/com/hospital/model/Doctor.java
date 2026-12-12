package com.hospital.model;

public class Doctor extends Person {
    private final String specialization;
    private final String availability;

    public Doctor(long id, String code, String name, String phone, String specialization, String availability) {
        super(id, code, name, phone);
        this.specialization = specialization;
        this.availability = availability;
    }

    @Override public String getPersonType() { return "Doctor"; }

    public String getSpecialization() { return specialization; }
    public String getAvailability() { return availability; }
}
