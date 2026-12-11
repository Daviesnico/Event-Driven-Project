# Architecture and Implementation Notes

## Layered structure
- `view`: Swing windows, panels and event handlers.
- `model`: domain objects (`Person`, `Patient`, `Doctor`).
- `dao`: SQL persistence and mapping.
- `util`: JDBC connection and validation.
- `Main`: application entry point.

## Event flow
A user action (for example, Register Patient) triggers an `ActionListener`. The handler validates fields, creates a `Patient` object and starts a `SwingWorker`. The worker calls `PatientDAO`, which uses a prepared statement and JDBC connection. On completion, the SwingWorker updates the table on the Swing Event Dispatch Thread.

## Inheritance and polymorphism
`Person` is abstract and contains common identity fields. `Patient` and `Doctor` extend it and override `getPersonType()`. A `Person` reference can refer to either subclass; invoking the overridden method demonstrates runtime dispatch. This is meaningful because both are people in the domain but have distinct roles.

## Layout managers
- `BorderLayout`: main window and content sections.
- `GridLayout`: dashboard statistic cards and data entry forms.
- `BoxLayout`: vertical sidebar.
- `CardLayout`: switches between application pages.

## Database relationships
- One patient can have many appointments and medical records.
- One doctor can have many appointments and medical records.
- A unique constraint on `(doctor_id, appointment_date, appointment_time)` prevents duplicate doctor slots.
- Foreign keys prevent orphan appointment and record references.

## Limitations
The current iteration does not yet provide login, full appointment UI, medical-record UI, report export or settings. A production deployment would require authentication, authorization, audit trails, encryption in transit, backups, privacy compliance, monitoring and security review.
