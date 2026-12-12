# Implementation Status Register

| Area | Status | Evidence |
|---|---|---|
| Login, password hashing, roles | Implemented | `view/LoginFrame.java`, `util/PasswordHasher.java`, `util/Session.java`, `dao/UserDAO.java` |
| Application shell (sidebar, header, pages) | Implemented | `view/MainFrame.java` |
| Dashboard (counts, 7-day chart, status overview, upcoming, recent) | Implemented | `view/pages/DashboardPage.java` |
| Patient create/search/update/delete | Implemented | `view/pages/PatientsPage.java`, `dao/PatientDAO.java` |
| Doctor create/search/update/delete | Implemented | `view/pages/DoctorsPage.java`, `dao/DoctorDAO.java` |
| Appointments: book, reschedule, complete, cancel, filter | Implemented, with conflict checks | `view/pages/AppointmentsPage.java`, `dao/AppointmentDAO.java` |
| Medical records create/search/update/delete | Implemented, hidden from receptionists | `view/pages/RecordsPage.java`, `dao/MedicalRecordDAO.java` |
| Reports, CSV export, printing | Implemented | `view/pages/ReportsPage.java`, `util/CsvExporter.java` |
| Settings: theme, change password, database status, user management | Implemented | `view/pages/SettingsPage.java` |
| Embedded fallback database with demo data | Implemented | `util/DatabaseConnection.java`, `util/DatabaseInitializer.java`, `util/DemoData.java` |
| Automated tests | 16 JUnit tests passing | `src/test/java` |
| Screenshots | Capture from the running application | `screenshots/` |

## Known limitations
- No audit log of who changed what.
- Role checks happen in the user interface. The database itself does not enforce per-role access.
- The schema keeps doctor time slots unique, so booking a slot that holds a cancelled visit replaces that cancelled entry.
- Not tested with screen readers. No localization.
