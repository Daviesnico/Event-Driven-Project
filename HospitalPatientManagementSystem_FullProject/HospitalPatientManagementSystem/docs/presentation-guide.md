# Individual Presentation and Demonstration Guide

## Suggested 8–10 minute demonstration
1. Introduce the Hospital Patient Management System and its purpose.
2. Explain the architecture: Swing view → validation/model → DAO → MySQL.
3. Launch the app and show the dashboard database status and totals.
4. Open Patients. Register a fictional patient using a valid ISO date (`YYYY-MM-DD`).
5. Search using a patient name or patient code.
6. Select a row, change a field and save the update.
7. Delete a test patient and explain the confirmation and foreign-key protection.
8. Open Doctors and register a fictional doctor.
9. Show MySQL Workbench queries to prove records persist.
10. Explain event listeners, layout managers, inheritance and polymorphism.
11. State honestly which modules remain incomplete.

## Code points to explain
- `Main.java`: starts Swing on the Event Dispatch Thread.
- `MainFrame.java`: builds navigation and responds to GUI events.
- `Person.java`: abstract parent with shared person fields.
- `Patient.java` and `Doctor.java`: subclasses override `getPersonType()`.
- `PatientDAO.java`: prepared SQL statements and CRUD operations.
- `DatabaseConnection.java`: reads DB configuration from environment variables.
- `SwingWorker`: prevents database work from blocking GUI interaction.

## Likely lecturer questions
**Q: What makes this event-driven?**  
A: The application waits for user events such as button clicks, text changes and table selection. Registered listeners invoke validation and persistence logic.

**Q: Why use prepared statements?**  
A: They bind user values separately from SQL syntax, reducing SQL injection risk and improving query handling.

**Q: What is polymorphism here?**  
A: `Patient` and `Doctor` are both `Person` objects. A `Person` reference can call `getPersonType()` and Java dispatches to the correct subclass override at runtime.

**Q: Why use SwingWorker?**  
A: Database operations may take time. SwingWorker performs work in the background and returns UI updates safely to Swing's event thread.

**Q: What are the database relationships?**  
A: Appointments and medical records reference both a patient and a doctor through foreign keys.

**Q: Is it a certified Digital Public Good?**  
A: No. It uses open-source practices and considers openness, accessibility and reuse, but no certification is claimed.

## Screenshot checklist
Capture real screenshots only after launching the app:
- Dashboard with database connected
- Patient form and populated table
- Patient search result
- Doctor registration and list
- MySQL tables/records in Workbench
Do not use mockups as evidence of implemented functionality.
