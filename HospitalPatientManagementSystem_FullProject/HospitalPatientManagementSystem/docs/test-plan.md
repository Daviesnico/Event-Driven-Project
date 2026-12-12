# Test Plan

No test execution is claimed in this document. Record actual outcomes after running the project in the target environment.

| Test ID | Test | Expected result | Type |
|---|---|---|---|
| T01 | Start MySQL and launch app with valid environment variables | Dashboard shows Connected | Manual |
| T02 | Stop MySQL and launch app | Clear database unavailable message; UI remains open | Manual |
| T03 | Submit patient form with blank name | Required-field warning | Manual |
| T04 | Enter malformed date | Date format warning | Manual |
| T05 | Enter invalid phone | Phone validation warning | Manual |
| T06 | Register valid patient | Row appears in table and database | Manual |
| T07 | Search by name or patient code | Matching rows appear | Manual |
| T08 | Select patient and update details | Updated values persist | Manual |
| T09 | Delete selected patient | Confirmation shown; row removed if no FK dependencies | Manual |
| T10 | Register doctor | Doctor row persists | Manual |
| T11 | Insert same doctor/date/time appointment twice | Second insert rejected by unique constraint | Manual SQL/DAO |
| T12 | Restart application | Previously stored data remains | Manual |
| T13 | Use keyboard Tab/Enter through patient form | Controls are reachable and usable | Manual |
| T14 | Review error dialogs | Messages are understandable and do not reveal secrets | Manual |

## Database verification
```sql
USE hospital_management;
SELECT * FROM patients;
SELECT * FROM doctors;
SELECT COUNT(*) FROM appointments;
SHOW CREATE TABLE appointments;
```

## Automated tests
Run `mvn test`. There are 16 JUnit 5 tests:
- `ValidationTest`: required fields, phone, ISO date, username and password rules.
- `PasswordHasherTest`: correct and wrong passwords, salting, malformed hashes.
- `CsvExporterTest`: quoting of commas, quotes and empty values.
- `AppointmentDAOTest`: runs against a throwaway embedded database (never production data). Checks demo seeding and login, refusal of doctor double-booking, rebooking a cancelled slot, rescheduling, and blocking deletion of a patient with appointments.
