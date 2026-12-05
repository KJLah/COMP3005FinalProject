INSERT INTO Member (first_name, last_name, email) VALUES
                                                      ('Alice', 'Smith', 'alice@example.com'),
                                                      ('Sarah', 'Marks', 'sarah@example.com'),
                                                      ('Shahd', 'Elsaman', 'shahd@example.com');

INSERT INTO Trainer (first_name, last_name, email) VALUES
                                                       ('Maya', 'Max', 'maya@fitnessclub.com'),
                                                       ('Max', 'Adam', 'max@fitnessclub.com'),
                                                       ('Rana', 'Jude', 'rana@fitnessclub');

INSERT INTO Room (name, capacity) VALUES
                                      ('Studio A', 20),
                                      ('Studio B', 45),
                                      ('Dance Hall A', 10),
                                      ('Private Class 1', 2);

INSERT INTO Equipment (room_id, name, status) VALUES
                                                  (3, 'Barbell #1,', 'Operational'),
                                                  (1, 'Bench Press #2', 'Under Maintenance'),
                                                  (2, 'Spin Bike #4', 'Operational'),
                                                  (1, 'Treadmill #1', 'Out of Service');

INSERT INTO MaintenanceLog (equipment_id, issue, reported_at, status, resolved_at) VALUES
                                                                                       (2, 'Bench seat cushion torn', '2026-12-01 09:30:00', 'In Progress', NULL),
                                                                                       (4, 'Resistance flywheel belt snapped', '2026-12-02 14:15:00', 'Open', NULL),
                                                                                       (1, 'rubber padding replaced', '2026-11-28 11:00:00', 'Resolved', '2026-11-30 16:00:00');

INSERT INTO GroupClass (name, trainer_id, room_id, start_time, end_time, capacity) VALUES
                                                                                       ('Morning Class', 1, 1, '2026-12-10 09:00:00', '2026-12-10 10:10:00', 18),
                                                                                       ('Evening class', 2, 2, '2026-12-10 18:00:00', '2026-12-11 16:00:00', 9),
                                                                                       ('Lifting basics classes', 3, 3, '2026-12-11 17:00:00', '2026-12-11 18:30:00', 6);

INSERT INTO PTSession (member_id, trainer_id, room_id, start_time, end_time) VALUES
    (1, 1, 4, '2026-12-10 09:09:00', '2026-12-10 12:10:00');

INSERT INTO Invoice (member_id, issue_date, total, status) VALUES
                                                               (1, '2026-11-10', 130.58, 'Paid'),
                                                               (2, '2023-12-17', 80.00, 'Partially Paid'),
                                                               (3, '2025-09-14', 100.00, 'Partially Paid');

INSERT INTO InvoiceLineItem (invoice_id, description, amount) VALUES
                                                                  (1, 'Premium Membership', 80.58),
                                                                  (1, 'One Personal Training Session', 50.00),
                                                                  (2, '2 Personal Training Sessions', 80.00),
                                                                  (3, 'Monthly Studio Access', 100.00);

INSERT INTO Payment (invoice_id, amount, method, paid_at) VALUES
                                                              (1, 130.58, 'Card', '2025-12-30 10:05:00'),
                                                              (2, 30.00, 'Cash', '2023-07-29 03:09:00'),
                                                              (3, 77.00, 'Cash', '2026-05-07 02:07:00');