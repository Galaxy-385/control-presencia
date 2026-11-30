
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
