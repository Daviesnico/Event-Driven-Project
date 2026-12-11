# Requirements Analysis and Assessment Mapping

## Project selection
The project is a Hospital Patient Management System, one of the domains explicitly listed on page 1 of the PROG209 brief. The brief's objective is a Java Swing interactive application demonstrating event-driven programming, Swing components, layout management, inheritance, polymorphism, accessibility and persistent storage.

## Functional requirements
| ID | Requirement | Current status |
|---|---|---|
| FR-01 | Display dashboard counts for patients, doctors and appointments | Implemented |
| FR-02 | Register, search, edit and delete patients | Implemented |
| FR-03 | Register and search/list doctors | Partially implemented (no edit/delete UI) |
| FR-04 | Book and cancel appointments | DAO methods implemented; UI incomplete |
| FR-05 | Create/retrieve medical records | Not implemented |
| FR-06 | Filter/export reports | Not implemented |
| FR-07 | Login and role-based access | Not implemented |
| FR-08 | Display database connection status | Implemented on dashboard |

## Non-functional requirements
- Desktop interface using Java Swing.
- Maintainable separation between model, DAO, utility and view packages.
- Prepared statements for data values.
- Database resources closed with try-with-resources.
- Database work initiated by the GUI runs in SwingWorker.
- Keyboard-operable standard Swing controls and understandable validation messages.
- Credentials supplied through environment variables, not committed source.

## Assessment matrix (100 marks)
| Criterion | Marks | Evidence in this project | Remaining work |
|---|---:|---|---|
| Individual presentation/demo | 25 | README demo outline and working patient/doctor/dashboard flows | Build all modules; rehearse live demonstration |
| GUI design/components | 15 | JFrame, JPanel, JButton, JLabel, JTextField, JComboBox, JTable, JScroll pane, JOptionPane | Screenshots and polish |
| Event handling | 10 | ActionListener, DocumentListener, MouseListener | Add appointment and remaining module listeners |
| Layout management | 10 | BorderLayout, GridLayout, BoxLayout, CardLayout | Explain layouts during demo |
| Inheritance/polymorphism | 15 | abstract Person; Patient/Doctor overrides `getPersonType()` | Add test/demo calling through Person reference |
| Database integration | 15 | MySQL schema, JDBC, DAO, prepared statements, CRUD for patients | Complete remaining DAOs and run database verification |
| DPG alignment | 5 | MIT license, modularity, accessibility considerations | Accessibility review and fuller DPG discussion |
| Documentation/GitHub | 5 | README, docs, license, Git workflow | Publish repository and invite lecturer |

## User roles and data
The current interface is a local administrative prototype without authentication. All seed data is fictional. Production access control is not implemented.
