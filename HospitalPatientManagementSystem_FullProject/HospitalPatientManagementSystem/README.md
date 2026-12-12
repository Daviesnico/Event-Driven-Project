# Hospital Patient Management System

A Java Swing desktop application for a PROG209 Event-Driven Programming project. It uses Java 21, Maven, JDBC, MySQL and the FlatLaf look and feel.

The app runs straight away: if MySQL is not available it falls back to a built-in H2 database that is filled with fictional demo data, so you can sign in and try every screen.

## Features
- **Sign in with roles.** Passwords are stored as salted PBKDF2 hashes. There are three roles: Administrator, Doctor and Receptionist.
- **Dashboard.** Headline counts, an appointments chart for the next 7 days, a status overview, the next booked visits and the most recently registered patients.
- **Patients.** Register, search (by name, patient number or phone), edit and delete patients. Patient numbers (`PAT-00001`) are assigned automatically.
- **Doctors.** Add, search, edit and delete doctors, with their specialization and availability.
- **Appointments.** Book, reschedule, complete and cancel visits.
  - Filter by date (upcoming, today, past) and by status.
  - A doctor or patient can't be double-booked, and the slot of a cancelled visit can be booked again.
- **Medical records.** Diagnosis, treatment notes and prescription for each visit. Receptionists can't open this screen.
- **Reports.** Completion and cancellation rates, doctor workload with printing, and CSV export (opens in Excel) for patients, appointments and records.
- **Settings.** Light/dark theme, change password, database status, and user management for administrators.
- **Clean interface.** A modern flat theme, painted icons, toasts, empty states, a right-click menu on every table, and double-click or Enter to open a row.

## Requirements
- Windows 10/11
- JDK 21
- IntelliJ IDEA (Community or Ultimate), which includes Maven
- MySQL Community Server 8+ (optional, see below)

## Run it
**In IntelliJ:** open the `HospitalPatientManagementSystem` folder, let Maven import, set the Project SDK to JDK 21, then run `src/main/java/com/hospital/Main.java`.

**From a terminal with Maven:**
```bash
mvn clean package           # compiles, runs the tests, builds target/hospital-pms.jar
java -jar target/hospital-pms.jar
```
`target/hospital-pms.jar` contains everything it needs, so you can also double-click it.

### Demo accounts (built-in database)
| Username | Password | Role |
|---|---|---|
| admin | admin123 | Administrator |
| doctor | doctor123 | Doctor |
| reception | reception123 | Receptionist |

Change the admin password under **Settings → Your account**. When the app connects to MySQL it creates only the `admin` account.

## Use MySQL
1. Start MySQL and run `database/database.sql` (for example `mysql -u root -p < database/database.sql`).
2. Set environment variables in your OS or under **Run → Edit Configurations → Environment variables** in IntelliJ:
   ```text
   DB_URL=jdbc:mysql://localhost:3306/hospital_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   DB_USER=root
   DB_PASSWORD=your_local_mysql_password
   ```
3. Start the app. The login screen and the header chip show **MySQL connected**. Missing tables and the first `admin` account are created automatically.

Optional: `HPMS_DB=mysql` stops the app from falling back to the built-in database, and `HPMS_DB=embedded` skips MySQL. The built-in database is stored in `%USERPROFILE%\.hospital-pms`; delete that folder to reset the demo data.

`.env.example` lists the variable names. Java does not read `.env` files, so set the variables as described above. Never commit passwords.

## Tests
`mvn test` runs the JUnit 5 tests:
- validation rules, password hashing and CSV escaping
- database tests against a throwaway embedded database: double-booking is refused, a cancelled slot can be booked again, rescheduling keeps the same appointment, and deleting a patient who has appointments is blocked

## Project layout
```text
src/main/java/com/hospital/
├── Main.java                 entry point: applies the theme, opens the login window
├── model/                    Person → Patient, Doctor; Appointment, MedicalRecord, User records
├── dao/                      JDBC data access (prepared statements, try-with-resources)
├── util/                     connection + fallback, schema setup, password hashing, session, validation, CSV
└── view/
    ├── LoginFrame, MainFrame sign-in window; sidebar + header + pages (CardLayout)
    ├── pages/                Dashboard, Patients, Doctors, Appointments, Records, Reports, Settings
    ├── dialogs/              create/edit forms
    └── ui/                   theme, icons, cards, table, chart, toast, form-dialog components
```

## Event-driven design
- `ActionListener`: buttons, menu items and filter combo boxes.
- `DocumentListener` with a 250 ms Swing `Timer`: live search that waits until you stop typing.
- `ListSelectionListener`: enables row actions only when a row is selected.
- `MouseListener`: double-click opens a row, right-click shows the row menu, hover tooltips on the chart.
- Key bindings: Enter opens a row, Enter saves a dialog, Esc cancels.
- `SwingWorker`: every database call runs off the Event Dispatch Thread, so the window never freezes.
- Layouts used: `BorderLayout`, `GridLayout`, `GridBagLayout`, `BoxLayout`, `FlowLayout` and `CardLayout`.

## Security and privacy warning
Use fictional records only. This educational prototype is not clinically validated and must not store real patient data. Before any real use it would need encryption, audit logging, backups, privacy compliance and a security review. Do not publish `.env`, passwords, or personal or medical information.

## License
MIT. See `LICENSE`.
