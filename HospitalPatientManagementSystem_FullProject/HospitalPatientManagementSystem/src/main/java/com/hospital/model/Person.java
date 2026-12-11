package com.hospital.model;

public abstract class Person {
    private long id;
    private String code;
    private String fullName;
    private String phone;

    protected Person(long id, String code, String fullName, String phone) {
        this.id = id; this.code = code; this.fullName = fullName; this.phone = phone;
    }
    public long getId() { return id; }
    public String getCode() { return code; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public void setId(long id) { this.id = id; }
    public void setCode(String code) { this.code = code; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public abstract String getPersonType();
    public String displayIdentity() { return getPersonType() + " | " + code + " | " + fullName; }
}
