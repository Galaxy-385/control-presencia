
CREATE TABLE IF NOT EXISTS people (
                                      id UUID PRIMARY KEY,
                                      employee_number VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL
    );
