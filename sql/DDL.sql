CREATE TABLE Room (
                      room_id SERIAL PRIMARY KEY,
                      name VARCHAR(100) NOT NULL UNIQUE,
                      capacity INT NOT NULL CHECK (capacity > 0)
);

CREATE TABLE GroupClass (
                            class_id SERIAL PRIMARY KEY,
                            name VARCHAR(100) NOT NULL,
                            trainer_id INT NOT NULL REFERENCES Trainer(trainer_id),
                            room_id INT NOT NULL REFERENCES Room(room_id),
                            start_time TIMESTAMP NOT NULL,
                            end_time TIMESTAMP NOT NULL,
                            capacity INT NOT NULL CHECK (capacity > 0),
                            CHECK (end_time > start_time)
);

CREATE TABLE Equipment (
                           equipment_id SERIAL PRIMARY KEY,
                           room_id INT NOT NULL REFERENCES Room(room_id),
                           name VARCHAR(100) NOT NULL,
                           status VARCHAR(30) NOT NULL DEFAULT 'Operational'
);

CREATE TABLE MaintenanceLog (
                                log_id SERIAL PRIMARY KEY,
                                equipment_id INT NOT NULL REFERENCES Equipment(equipment_id),
                                issue TEXT NOT NULL,
                                reported_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                status VARCHAR(30) NOT NULL DEFAULT 'Open',
                                resolved_at TIMESTAMP
);

CREATE TABLE Invoice (
                         invoice_id SERIAL PRIMARY KEY,
                         member_id INT NOT NULL REFERENCES Member(member_id),
                         issue_date DATE NOT NULL DEFAULT CURRENT_DATE,
                         total NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (total >= 0),
                         status VARCHAR(30) NOT NULL DEFAULT 'Unpaid'
);

CREATE TABLE InvoiceLineItem (
                                 item_id SERIAL PRIMARY KEY,
                                 invoice_id INT NOT NULL REFERENCES Invoice(invoice_id) ON DELETE CASCADE,
                                 description VARCHAR(200) NOT NULL,
                                 amount NUMERIC(10, 2) NOT NULL CHECK (amount >= 0)
);

CREATE TABLE Payment (
                         payment_id SERIAL PRIMARY KEY,
                         invoice_id INT NOT NULL REFERENCES Invoice(invoice_id),
                         amount NUMERIC(10, 2) NOT NULL CHECK (amount > 0),
                         method VARCHAR(50) NOT NULL,
                         paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ptsession_trainer_start ON PTSession(trainer_id, start_time);