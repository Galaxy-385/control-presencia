
CREATE TABLE IF NOT EXISTS people (
                                      id UUID PRIMARY KEY,
                                      employee_number TEXT NOT NULL,
                                      full_name TEXT NOT NULL,

                                      CONSTRAINT uq_people_employee_number
                                      UNIQUE (employee_number),

    CONSTRAINT chk_people_employee_number
    CHECK (BTRIM(employee_number) <> ''),

    CONSTRAINT chk_people_full_name
    CHECK (BTRIM(full_name) <> '')
    );


CREATE TABLE IF NOT EXISTS attendance_records (
                                                  id UUID PRIMARY KEY,
                                                  person_id UUID NOT NULL,
                                                  date_time TIMESTAMP NOT NULL,
                                                  event_type VARCHAR(20) NOT NULL,
    origin VARCHAR(100) NOT NULL,

    CONSTRAINT fk_attendance_person
    FOREIGN KEY (person_id)
    REFERENCES people(id),

    CONSTRAINT chk_attendance_event_type
    CHECK (event_type IN ('CLOCK_IN', 'CLOCK_OUT'))
    );

CREATE INDEX IF NOT EXISTS idx_attendance_person_datetime
    ON attendance_records (person_id, date_time);


CREATE TABLE IF NOT EXISTS schedules (
                                         id UUID PRIMARY KEY,
                                         name VARCHAR(100) NOT NULL,
    schedule_type VARCHAR(20) NOT NULL,

    CONSTRAINT chk_schedule_type
    CHECK (schedule_type IN ('CONTINUOUS', 'SPLIT'))
    );


CREATE TABLE IF NOT EXISTS schedule_time_slots (
                                                   id UUID PRIMARY KEY,
                                                   schedule_id UUID NOT NULL,
                                                   slot_order INTEGER NOT NULL,
                                                   start_time TIME NOT NULL,
                                                   end_time TIME NOT NULL,

                                                   CONSTRAINT fk_time_slot_schedule
                                                   FOREIGN KEY (schedule_id)
    REFERENCES schedules(id)
    ON DELETE CASCADE,

    CONSTRAINT uq_schedule_slot_order
    UNIQUE (schedule_id, slot_order),

    CONSTRAINT chk_time_slot_order
    CHECK (slot_order >= 0),

    CONSTRAINT chk_time_slot_times
    CHECK (start_time <> end_time)
    );


CREATE TABLE IF NOT EXISTS schedule_working_days (
                                                     schedule_id UUID NOT NULL,
                                                     day_of_week VARCHAR(20) NOT NULL,

    CONSTRAINT fk_working_day_schedule
    FOREIGN KEY (schedule_id)
    REFERENCES schedules(id)
    ON DELETE CASCADE,

    CONSTRAINT pk_schedule_working_days
    PRIMARY KEY (schedule_id, day_of_week),

    CONSTRAINT chk_schedule_day
    CHECK (day_of_week IN (
           'MONDAY', 'TUESDAY', 'WEDNESDAY',
           'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'
                          ))
    );


CREATE TABLE IF NOT EXISTS schedule_assignments (
                                                    id UUID PRIMARY KEY,
                                                    person_id UUID NOT NULL,
                                                    schedule_id UUID NOT NULL,
                                                    start_date DATE NOT NULL,
                                                    end_date DATE,

                                                    CONSTRAINT fk_assignment_person
                                                    FOREIGN KEY (person_id)
    REFERENCES people(id),

    CONSTRAINT fk_assignment_schedule
    FOREIGN KEY (schedule_id)
    REFERENCES schedules(id),

    CONSTRAINT chk_assignment_dates
    CHECK (end_date IS NULL OR end_date >= start_date)
    );

CREATE INDEX IF NOT EXISTS idx_assignment_person
    ON schedule_assignments(person_id);


CREATE TABLE IF NOT EXISTS on_call_duties (
                                              id UUID PRIMARY KEY,
                                              person_id UUID NOT NULL,
                                              start_date_time TIMESTAMP NOT NULL,
                                              end_date_time TIMESTAMP NOT NULL,

                                              CONSTRAINT fk_on_call_person
                                              FOREIGN KEY (person_id)
    REFERENCES people(id),

    CONSTRAINT chk_on_call_dates
    CHECK (end_date_time > start_date_time)
    );

CREATE INDEX IF NOT EXISTS idx_on_call_person
    ON on_call_duties(person_id);


CREATE TABLE IF NOT EXISTS incidents (
                                         id UUID PRIMARY KEY,
                                         person_id UUID NOT NULL,
                                         incident_date DATE NOT NULL,
                                         incident_type VARCHAR(30) NOT NULL,
    description TEXT NOT NULL,

    CONSTRAINT fk_incident_person
    FOREIGN KEY (person_id)
    REFERENCES people(id),

    CONSTRAINT chk_incident_type
    CHECK (incident_type IN (
           'ABSENCE',
           'LATENESS',
           'EARLY_DEPARTURE',
           'OTHER'
                            ))
    );

CREATE INDEX IF NOT EXISTS idx_incident_person_date
    ON incidents(person_id, incident_date);
