# COMP3005FinalProject

## Team Task Breakdown

| Member | Area | Operations | Advanced SQL | Other Responsibilities |
|---|---|---|---|---|
| Person 1 – [Name] | Member side | Registration, Profile Management, Health History, Dashboard | View (`member_dashboard`) | Main menu / app entry, DB connection, README |
| Person 2 – [Name] | Scheduling | Set Availability, Schedule View, PT Session Scheduling, Group Class Registration | Trigger (prevent overlapping availability) | ERD.pdf (ER diagram, mapping, normalization) |
| Person 3 - Shahd Elsaman | Admin side | Room Booking, Class Management, Equipment Maintenance, Billing & Payment | Index on `PTSession(trainer_id, start_time)` | Demo video (recording, editing, upload) |

---

### Shared Tasks (All Members)

- [ ] Design the ER diagram (entities, relationships, cardinalities)
- [ ] Agree on table names, column names, and keys
- [ ] Write `CREATE TABLE` statements for own tables in `sql/DDL.sql`
- [ ] Add 3–5 sample records per own table in `sql/DML.sql`
- [ ] Test each own operation with one success case and one failure case
- [ ] Integrate own functions into the main menu
- [ ] Present own section in the demo video

---

### Person 1 – Khadija: Member Functions

**Tables**
- `Member` (member_id, first_name, last_name, email UNIQUE, date_of_birth, gender, phone)
- `FitnessGoal` (goal_id, member_id FK, goal_type, target_value, target_date, status)
- `HealthMetric` (metric_id, member_id FK, recorded_at, weight, height, heart_rate, body_fat)

**Operations**
- [ ] **User Registration**: create a new member with a unique email
  - Failure case: duplicate email is rejected
- [ ] **Profile Management**: update personal details and fitness goals
  - Failure case: invalid goal value is rejected
- [ ] **Health History**: insert time-stamped metric entries (no overwriting) and display history
  - Failure case: member does not exist
- [ ] **Dashboard**: show latest metrics, active goals, past class count, upcoming sessions
  - Edge case: new member with no data displays empty results without errors

**Advanced SQL**
- [ ] Create the `member_dashboard` view

**Other**
- [ ] Main menu with role selection (Member / Trainer / Admin)
- [ ] Database connection file
- [ ] README.md (setup instructions, how to run, video link)

---

### Person 2 – [Name]: Trainer & Scheduling Functions

**Tables**
- `Trainer` (trainer_id, first_name, last_name, email UNIQUE, specialty)
- `TrainerAvailability` (availability_id, trainer_id FK, start_time, end_time)
- `PTSession` (session_id, member_id FK, trainer_id FK, room_id FK, start_time, end_time, status)
- `ClassRegistration` (member_id FK, class_id FK, registered_at), PK = (member_id, class_id)

**Operations**
- [ ] **Set Availability** (Trainer): add or update availability windows
  - Failure case: overlapping window is rejected
- [ ] **Schedule View** (Trainer): list assigned PT sessions and classes
  - Edge case: trainer with no assignments
- [ ] **PT Session Scheduling** (Member): book or reschedule a session, validating trainer availability and room conflicts
  - Failure case: trainer unavailable or room already booked
- [ ] **Group Class Registration** (Member): register for a class if capacity permits
  - Failure case: class full or member already registered

**Advanced SQL**
- [ ] Create a trigger on `TrainerAvailability` that prevents overlapping time windows for the same trainer

**Other**
- [ ] `docs/ERD.pdf`: ER diagram, ER-to-relational mapping, normalization (3NF) explanation

---

### Person 3 – [Shahd Elsaman]: Administrative Functions

**Tables**
- `Room` (room_id, name, capacity)
- `GroupClass` (class_id, name, trainer_id FK, room_id FK, start_time, end_time, capacity)
- `Equipment` (equipment_id, room_id FK, name, status)
- `MaintenanceLog` (log_id, equipment_id FK, issue, reported_at, status, resolved_at)
- `Invoice` (invoice_id, member_id FK, issue_date, total, status)
- `InvoiceLineItem` (item_id, invoice_id FK, description, amount)
- `Payment` (payment_id, invoice_id FK, amount, method, paid_at)

**Operations**
- [ ] **Room Booking**: assign rooms to classes or PT sessions, preventing double-booking
  - Failure case: room already booked at that time
- [ ] **Class Management**: create classes and update trainer, room, time, or capacity
  - Failure case: class capacity exceeds room capacity
- [ ] **Equipment Maintenance**: log issues, update repair status, mark resolved
  - Failure case: equipment does not exist
- [ ] **Billing & Payment**: generate invoices, add line items, record payments, update status
  - Failure case: overpayment or paying an already-paid invoice

**Advanced SQL**
- [ ] Create an index on `PTSession(trainer_id, start_time)` to speed up availability and conflict checks

**Other**
- [ ] Record, edit, and upload the demo video (YouTube unlisted, max 15 minutes)
- [ ] Verify the video link works without signing in

---

### Timeline

| Phase | Tasks | Owner |
|---|---|---|
| 1 | ER diagram, schema agreement, DDL.sql, DML.sql | All |
| 2 | Implement own operations and advanced SQL feature | Each member |
| 3 | Integrate into main menu, full testing | All |
| 4 | ERD.pdf, README, demo video, final submission | Person 2, Person 1, Person 3 |
