# Entity Relationship Diagram

```mermaid
erDiagram
 USERS {
  BIGINT id PK
  VARCHAR username UK
  VARCHAR password_hash
  VARCHAR role
 }
 PATIENTS {
  BIGINT id PK
  VARCHAR patient_code UK
  VARCHAR full_name
  DATE date_of_birth
  VARCHAR sex
  VARCHAR phone
  VARCHAR address
 }
 DOCTORS {
  BIGINT id PK
  VARCHAR doctor_code UK
  VARCHAR full_name
  VARCHAR specialization
  VARCHAR phone
 }
 APPOINTMENTS {
  BIGINT id PK
  BIGINT patient_id FK
  BIGINT doctor_id FK
  DATE appointment_date
  TIME appointment_time
  VARCHAR status
 }
 MEDICAL_RECORDS {
  BIGINT id PK
  BIGINT patient_id FK
  BIGINT doctor_id FK
  DATE visit_date
  TEXT diagnosis
 }
 PATIENTS ||--o{ APPOINTMENTS : books
 DOCTORS ||--o{ APPOINTMENTS : attends
 PATIENTS ||--o{ MEDICAL_RECORDS : owns
 DOCTORS ||--o{ MEDICAL_RECORDS : writes
```

The diagram describes the SQL schema in `database/database.sql`. `users` is reserved for the planned authentication module.
