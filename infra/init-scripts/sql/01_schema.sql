CREATE SCHEMA IF NOT EXISTS afo_flights;
CREATE SCHEMA IF NOT EXISTS afo_cargo;

-- flights

-- every change is one event row

-- the entire event in the jsonb, the other columns repeat search and sort

CREATE TABLE afo_flights.flight_event (
    event_id                 UUID PRIMARY KEY,
    flight_number            VARCHAR(10) NOT NULL,
    scheduled_departure_date DATE NOT NULL,
    departure_airport        VARCHAR(3) NOT NULL,
    type                     VARCHAR(30) NOT NULL,
    -- stored events never change
    version                  INT NOT NULL,
    point_in_time            TIMESTAMPTZ NOT NULL,
    payload                  JSONB NOT NULL
);

CREATE INDEX flight_event_by_flight
    ON afo_flights.flight_event (flight_number, scheduled_departure_date, departure_airport, point_in_time);

-- one flight per number, date and airport
CREATE UNIQUE INDEX flight_event_one_created_per_flight
    ON afo_flights.flight_event (flight_number, scheduled_departure_date, departure_airport) WHERE type = 'CREATED';

-- read model for the flight list, kept up to date from the events (cqrs)
CREATE TABLE afo_flights.flight_overview (
    id                       UUID PRIMARY KEY,
    flight_number            VARCHAR(10) NOT NULL,
    scheduled_departure_date DATE NOT NULL,
    departure_airport        VARCHAR(3) NOT NULL,
    arrival_airport          VARCHAR(3) NOT NULL,
    aircraft_registration    VARCHAR(20) NOT NULL,
    state                    VARCHAR(10) NOT NULL,
    std                      TIMESTAMPTZ NOT NULL,
    sta                      TIMESTAMPTZ NOT NULL,
    etd                      TIMESTAMPTZ NOT NULL,
    eta                      TIMESTAMPTZ NOT NULL,
    atd                      TIMESTAMPTZ,
    ata                      TIMESTAMPTZ,
    load_finalised           BOOLEAN NOT NULL,
    CONSTRAINT uq_flight_overview UNIQUE (flight_number, scheduled_departure_date, departure_airport)
);

-- the events the read model already handled
CREATE TABLE afo_flights.projected_event (
    event_id UUID PRIMARY KEY
);

CREATE TABLE afo_flights.flight_policy (
    id                              INT PRIMARY KEY,
    loading_window_opening_seconds  BIGINT NOT NULL,
    loading_window_closing_seconds  BIGINT NOT NULL,
    actual_time_tolerance_seconds   BIGINT NOT NULL,
    retention_seconds               BIGINT NOT NULL
);

-- cargo

CREATE TABLE afo_cargo.flight_load (
    id          UUID PRIMARY KEY,
    flight_number VARCHAR(10) NOT NULL,
    scheduled_departure_date DATE NOT NULL,
    departure_airport VARCHAR(3) NOT NULL,
    flight_destination VARCHAR(3) NOT NULL,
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
    destination     VARCHAR(3) NOT NULL,
    position        VARCHAR(5)
);

CREATE TABLE afo_cargo.cargo_policy (
    id                                  INT PRIMARY KEY,
    max_lateral_weight_difference_percent NUMERIC(5, 2) NOT NULL,
    offloading_check_kind               VARCHAR(10) NOT NULL
);

-- event publication registry

CREATE SCHEMA IF NOT EXISTS afo_events;

CREATE TABLE afo_events.event_publication
(
    id                     UUID NOT NULL,
    listener_id            TEXT NOT NULL,
    event_type             TEXT NOT NULL,
    serialized_event       TEXT NOT NULL,
    publication_date       TIMESTAMP WITH TIME ZONE NOT NULL,
    completion_date        TIMESTAMP WITH TIME ZONE,
    status                 TEXT,
    completion_attempts    INT,
    last_resubmission_date TIMESTAMP WITH TIME ZONE,
    PRIMARY KEY (id)
);
CREATE INDEX event_publication_serialized_event_hash_idx ON afo_events.event_publication USING hash(serialized_event);
CREATE INDEX event_publication_by_completion_date_idx ON afo_events.event_publication (completion_date);
