-- demo data: 10 routes x 10 days (4 days ago .. 5 days ahead) = 100 flights, each with a load and 4-12 ULDs
-- dates are relative to the moment this runs, so past flights are landed and future ones are open for loading

INSERT INTO afo_flights.flight_policy (id, loading_window_opening_seconds, loading_window_closing_seconds,
                                       actual_time_tolerance_seconds, flight_retention_days)
VALUES (1, 43200, 1200, 300, 7)
    ON CONFLICT (id) DO NOTHING;

INSERT INTO afo_cargo.cargo_policy (id, max_lateral_weight_difference_percent, offloading_check_kind)
VALUES (1, 10.00, 'HARD')
    ON CONFLICT (id) DO NOTHING;

CREATE TEMP TABLE seed_route (idx INT, fn TEXT, dep TEXT, arr TEXT, std_time TIME, minutes INT, reg TEXT, unit TEXT);
INSERT INTO seed_route VALUES
                           (0, 'HJ221', 'BRU', 'ATH', '06:45', 205, 'SXBAA', 'KG'),
                           (1, 'HJ223', 'BRU', 'FRA', '08:30',  70, 'OOAFA', 'KG'),
                           (2, 'HJ225', 'BRU', 'LHR', '09:15',  65, 'OOAFB', 'KG'),
                           (3, 'HJ227', 'BRU', 'MAD', '11:00', 140, 'OOAFC', 'KG'),
                           (4, 'HJ229', 'BRU', 'DXB', '13:20', 380, 'OOAFD', 'KG'),
                           (5, 'HJ231', 'BRU', 'JFK', '15:00', 500, 'OOAFE', 'LB'),
                           (6, 'HJ233', 'BRU', 'IST', '17:40', 215, 'OOAFF', 'KG'),
                           (7, 'HJ235', 'BRU', 'NBO', '20:10', 500, 'OOAFG', 'KG'),  -- lands next day
                           (8, '3V11',  'LGG', 'ATH', '22:30', 210, 'OOTNA', 'KG'),  -- lands next day
                           (9, '3V13',  'LGG', 'CDG', '05:50',  60, 'OOTNB', 'KG');

CREATE TEMP TABLE seed_flight AS
WITH base AS (
    SELECT r.*,
           d.day_no,
           current_date + d.day_no - 4 AS dep_date,
           (current_date + d.day_no - 4 + r.std_time) AT TIME ZONE 'UTC' AS std,
           CASE WHEN (d.day_no + r.idx) % 4 = 0 THEN 25 ELSE 0 END AS dep_delay,
           CASE WHEN (d.day_no * 3 + r.idx) % 7 = 0 THEN 15 ELSE 0 END AS arr_delay
    FROM seed_route r
    CROSS JOIN generate_series(0, 9) AS d(day_no)
), est AS (
    SELECT b.*,
           b.std + make_interval(mins => b.minutes) AS sta,
           b.std + make_interval(mins => b.dep_delay) AS etd,
           b.std + make_interval(mins => b.minutes + b.dep_delay + b.arr_delay) AS eta
    FROM base b
)
SELECT gen_random_uuid() AS flight_id,
       gen_random_uuid() AS load_id,
       e.*,
       CASE WHEN e.eta < now() - INTERVAL '30 minutes' THEN 'LANDED'
    WHEN e.etd < now() - INTERVAL '10 minutes' THEN 'DEPARTED'
    ELSE 'SCHEDULED' END AS state
FROM est e;

INSERT INTO afo_flights.flight (id, flight_number, scheduled_departure_date, departure_airport, std, sta,
                                arrival_airport, aircraft_registration, state, atd, ata, load_finalised)
SELECT flight_id, fn, dep_date, dep, std, sta, arr, reg, state,
       CASE WHEN state <> 'SCHEDULED' THEN etd END,
       CASE WHEN state = 'LANDED' THEN eta END,
       state <> 'SCHEDULED'
FROM seed_flight;

-- delay.id is what the app reads as the delay id; delay_id is not mapped, so it gets the same value
INSERT INTO afo_flights.delay (id, delay_id, flight_id, code, minutes, description, type)
SELECT u, u, flight_id, '93', dep_delay, 'Late arrival of inbound aircraft', 'DEPARTURE'
FROM (SELECT gen_random_uuid() AS u, * FROM seed_flight WHERE dep_delay > 0) s;

INSERT INTO afo_flights.delay (id, delay_id, flight_id, code, minutes, description, type)
SELECT u, u, flight_id, '84', arr_delay, 'ATC restriction at destination', 'ARRIVAL'
FROM (SELECT gen_random_uuid() AS u, * FROM seed_flight WHERE arr_delay > 0) s;

INSERT INTO afo_cargo.flight_load (id, flight_number, scheduled_departure_date, departure_airport,
                                   flight_destination, aircraft_type, finalised)
SELECT load_id, fn, dep_date, dep, arr, 'B747-400F', state <> 'SCHEDULED'
FROM seed_flight;

-- even ULD count, paired left/right per row with near-equal weights, so finalised loads pass lateral balance;
-- every ULD goes to the flight's destination, so offloading passes too; scheduled loads are left unplaced
INSERT INTO afo_cargo.uld_booking (id, flight_load_id, uld_code, weight_value, weight_unit, destination, position)
SELECT gen_random_uuid(),
       f.load_id,
       (ARRAY['AKE', 'PMC', 'PAG', 'AAP'])[1 + k % 4]
           || lpad((10000 + (f.idx * 10 + f.day_no) * 12 + k)::TEXT, 5, '0')
           || left(f.fn, 2),
       800 + ((k + 1) / 2 * 173 + f.idx * 31) % 1400 + (k % 2) * 20,
       f.unit,
       f.arr,
       CASE WHEN f.state <> 'SCHEDULED'
            THEN (ARRAY['C', 'D', 'E', 'F', 'G', 'H'])[(k + 1) / 2] || CASE WHEN k % 2 = 1 THEN 'L' ELSE 'R' END
END
FROM seed_flight f
CROSS JOIN LATERAL generate_series(1, 4 + 2 * ((f.idx + f.day_no) % 5)) AS k;

DROP TABLE seed_flight;
DROP TABLE seed_route;
