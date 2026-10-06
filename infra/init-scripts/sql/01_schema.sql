CREATE SCHEMA IF NOT EXISTS kdg_flights;
CREATE SCHEMA IF NOT EXISTS afo_cargo;

-- flights

CREATE TABLE kdg_flights.flight (
    id          UUID PRIMARY KEY,
    flight_number VARCHAR(10) NOT NULL,
    scheduled_departure_date DATE NOT NULL,
    departure_airport CHAR(3) NOT NULL,
    std         TIMESTAMPTZ NOT NULL,
    sta         TIMESTAMPTZ NOT NULL,
    arrival_airport CHAR(3) NOT NULL,
    aircraft_registration VARCHAR(20) NOT NULL,
    state       VARCHAR(20) NOT NULL,
    atd         TIMESTAMPTZ,
    ata         TIMESTAMPTZ,
    load_finalised BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_flight UNIQUE (flight_number, scheduled_departure_date, departure_airport)
);

CREATE TABLE kdg_flights.delay (
    id          UUID PRIMARY KEY,
    delay_id    UUID NOT NULL,
    flight_id   UUID NOT NULL REFERENCES kdg_flights.flight (id) ON DELETE CASCADE,
    code        VARCHAR(10) NOT NULL,
    minutes     INT NOT NULL,
    description TEXT NOT NULL,
    type        VARCHAR(20) NOT NULL
);

CREATE TABLE kdg_flights.flight_policy (
    id                              INT PRIMARY KEY,
    loading_window_opening_seconds  BIGINT NOT NULL,
    loading_window_closing_seconds  BIGINT NOT NULL,
    actual_time_tolerance_seconds   BIGINT NOT NULL,
    flight_retention_days           INT NOT NULL
);

-- cargo

CREATE TABLE afo_cargo.flight_load (
    id          UUID PRIMARY KEY,
    flight_number VARCHAR(10) NOT NULL,
    scheduled_departure_date DATE NOT NULL,
    departure_airport CHAR(3) NOT NULL,
    flight_destination CHAR(3) NOT NULL,
    aircraft_type VARCHAR(20) NOT NULL,
    finalised   BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_flight_load UNIQUE (flight_number, scheduled_departure_date, departure_airport)
);

CREATE TABLE afo_cargo.uld_booking (
    id              UUID PRIMARY KEY,
    flight_load_id  UUID NOT NULL REFERENCES afo_cargo.flight_load (id) ON DELETE CASCADE,
    uld_code        VARCHAR(20) NOT NULL,
    weight_value    NUMERIC(19, 2) NOT NULL,
    weight_unit     VARCHAR(5) NOT NULL,
    destination     CHAR(3) NOT NULL,
    position        VARCHAR(5)
);

CREATE TABLE afo_cargo.cargo_policy (
    id                                  INT PRIMARY KEY,
    max_lateral_weight_difference_percent NUMERIC(5, 2) NOT NULL,
    offloading_check_kind               VARCHAR(10) NOT NULL
);
