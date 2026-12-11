# Class Diagram

```mermaid
classDiagram
 class Person {
  <<abstract>>
  -long id
  -String code
  -String fullName
  -String phone
  +getPersonType()* String
  +displayIdentity() String
 }
 class Patient {
  -LocalDate dateOfBirth
  -String sex
  -String address
  +getPersonType() String
 }
 class Doctor {
  -String specialization
  -String availability
  +getPersonType() String
 }
 Person <|-- Patient
 Person <|-- Doctor
 class PatientDAO {
  +findAll(query) List
  +insert(patient) void
  +update(patient) void
  +delete(id) void
 }
 class DoctorDAO {
  +findAll(query) List
  +insert(doctor) void
 }
 PatientDAO ..> Patient
 DoctorDAO ..> Doctor
```

`Person` defines the common contract. Each concrete subclass supplies its own person type through method overriding.
