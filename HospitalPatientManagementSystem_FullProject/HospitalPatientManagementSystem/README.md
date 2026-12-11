# Hospital Patient Management System

A Java Swing desktop application for a PROG209 Event-Driven Programming project. It uses Java 21, Maven, JDBC and MySQL.

> **Implementation status:** This package contains a runnable foundation with dashboard counts, patient CRUD, doctor registration/listing, search, event listeners, background database work, SQL schema, diagrams and academic documentation. Appointment DAO operations are present, but the booking screen is not yet connected. Medical Records, Reports, Settings and authentication/roles are documentation/planned modules, not complete user-facing features. Do not present these as implemented.

## Requirements
- Windows 10/11
- JDK 21
- IntelliJ IDEA Community or Ultimate
- MySQL Community Server 8+
- Git (for version control)

## Open in IntelliJ IDEA
1. Extract the ZIP.
2. Start IntelliJ IDEA and choose **Open**.
3. Select the extracted `HospitalPatientManagementSystem` folder.
4. Trust the project if prompted and allow Maven to import dependencies.
5. Set Project SDK to JDK 21: **File → Project Structure → Project → SDK**.
6. Wait for Maven dependency indexing to finish.

## Create the database
1. Start MySQL Server.
2. Open MySQL Workbench or the MySQL command line.
3. Run the complete script `database/database.sql`.
4. The script creates `hospital_management`, tables, indexes, foreign keys and clearly fictional demonstration rows.

Command-line example:
```bash
mysql -u root -p < database/database.sql
```

## Configure the connection
Set environment variables before launching IntelliJ (or configure them in **Run → Edit Configurations → Environment variables**):
```text
DB_URL=jdbc:mysql://localhost:3306/hospital_management?useSSL=false&serverTimezone=UTC
DB_USER=root
DB_PASSWORD=your_local_mysql_password
```
`.env.example` documents the names. Java does not automatically load `.env`; set the variables in your OS or IntelliJ. Never commit passwords. The application uses environment variables and does not contain a real credential.

## Run
In IntelliJ, open `src/main/java/com/hospital/Main.java` and click the green Run icon.
Or run:
```bash
mvn clean compile
mvn exec:java
```

## Current features
- Swing dashboard and navigation sidebar
- Dashboard totals from MySQL
- Patient registration, search, update and delete
- Doctor registration and search/listing
- Patient/doctor domain model using abstract `Person`, `Patient`, and `Doctor`
- Prepared statements, try-with-resources and foreign-key schema
- Swing `ActionListener`, `DocumentListener`, and `MouseListener`
- `BorderLayout`, `GridLayout`, and `BoxLayout`
- SwingWorker for database work initiated by the interface
- Validation and error dialogs

## Known gaps before final submission
- Add login UI, secure password hashing, role checks and user creation.
- Complete appointment form/table, patient/doctor selection, rescheduling, cancellation UI and conflict feedback. The database has a unique doctor/date/time constraint and `AppointmentDAO` has book/cancel methods.
- Implement Medical Records DAO/UI with authorization controls.
- Implement report filtering/export/printing.
- Implement settings/preferences and a logout-to-login flow.
- Add automated tests and run them against a configured test environment.
- Capture screenshots from the actual running application.
- Review privacy, backup, access-control and production deployment requirements.

## Project layout
```text
HospitalPatientManagementSystem/
├── pom.xml
├── README.md
├── LICENSE
├── .gitignore
├── .env.example
├── database/database.sql
├── docs/
├── src/main/java/com/hospital/
│   ├── Main.java
│   ├── model/
│   ├── dao/
│   ├── util/
│   └── view/
└── screenshots/
```

## Git and GitHub workflow
```bash
git init
git add .
git commit -m "chore: create hospital management project"
git branch feature/patient-management
git checkout feature/patient-management
# make and verify changes
git add .
git commit -m "feat: implement patient management"
git push -u origin feature/patient-management
```
Create a GitHub repository, add it as remote, then push:
```bash
git remote add origin https://github.com/YOUR-USERNAME/hospital-patient-management.git
git branch -M main
git push -u origin main
```
Use GitHub Issues for tasks, branches for features, and Pull Requests for review. Invite the lecturer under **Repository → Settings → Collaborators → Add people** using the lecturer's GitHub username/email. Confirm the repository visibility and sharing requirements with the lecturer.

## Suggested commit sequence
- `chore: initialize Maven project`
- `feat: add MySQL schema and connection utility`
- `feat: implement patient model and DAO`
- `feat: add patient Swing interface`
- `feat: add doctor registration`
- `docs: add architecture and test plan`

## Accessibility and DPG considerations
Use labels, keyboard focus, readable contrast, clear validation and standard Swing controls. MIT licensing and a public GitHub repository support openness and reuse. Modular packages support maintainability. This is an educational prototype and is **not certified as a Digital Public Good**. Before real-world use, add security, privacy, audit logging, backups, localization and accessibility testing.

## Security and privacy warning
Use fictional records only. This educational prototype is not clinically validated and must not store real patient data. Do not publish `.env`, passwords, or personal/medical information.
