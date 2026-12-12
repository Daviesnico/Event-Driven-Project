# Architecture and Implementation Notes

## Layered structure
- `view`: `LoginFrame` and `MainFrame` windows; `view.pages` (one panel per screen), `view.dialogs` (create/edit forms) and `view.ui` (theme, icons and reusable components such as `Card`, `DataTable`, `BarChart`, `Toast` and `FormDialog`).
- `model`: domain objects (`Person`, `Patient`, `Doctor`) and records (`Appointment`, `MedicalRecord`, `User`, `DoctorWorkload`).
- `dao`: SQL persistence and mapping.
- `util`: JDBC connection with embedded fallback, schema setup, password hashing, session/roles, validation and CSV export.
- `Main`: application entry point.

## Event flow
A user action (for example, Register Patient) triggers an `ActionListener`. The handler validates fields, creates a `Patient` object and starts a `SwingWorker`. The worker calls `PatientDAO`, which uses a prepared statement and JDBC connection. On completion, the SwingWorker updates the table on the Swing Event Dispatch Thread.

## Inheritance and polymorphism
`Person` is abstract and contains common identity fields. `Patient` and `Doctor` extend it and override `getPersonType()`. A `Person` reference can refer to either subclass; invoking the overridden method demonstrates runtime dispatch. This is meaningful because both are people in the domain but have distinct roles.

## Layout managers
- `BorderLayout`: main window and content sections.
- `GridLayout`: dashboard statistic cards and data entry forms.
- `BoxLayout`: vertical sidebar and the login form.
- `GridBagLayout`: dashboard, reports, settings and dialog forms.
- `FlowLayout`: toolbars and button rows.
- `CardLayout`: switches between application pages.

## Database relationships
- One patient can have many appointments and medical records.
- One doctor can have many appointments and medical records.
- A unique constraint on `(doctor_id, appointment_date, appointment_time)` prevents duplicate doctor slots.
- Foreign keys prevent orphan appointment and record references.

## Database selection
`DatabaseConnection.initialize()` tries MySQL first (`DB_URL`, `DB_USER`, `DB_PASSWORD`, 3-second timeout). If MySQL is unreachable it uses an embedded H2 database in MySQL compatibility mode, stored in `~/.hospital-pms`. `DatabaseInitializer` then creates any missing tables and the first administrator; the embedded database also gets fictional demo data.

## Limitations
A production deployment would require audit trails, database-level authorization, encryption in transit, backups, privacy compliance, monitoring and a security review.
