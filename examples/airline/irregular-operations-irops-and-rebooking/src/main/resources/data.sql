-- Fictional carrier Bluefin Air (BF). Times are relative to start-up so the sample never goes stale.
INSERT INTO flight (id, flight_number, origin, destination, scheduled_departure, delay_minutes, seats_available, status, version) VALUES
 (1, 'BF210', 'LHR', 'JFK', DATEADD('HOUR', 6,  CURRENT_TIMESTAMP), 0, 0, 'SCHEDULED', 0),
 (2, 'BF212', 'LHR', 'JFK', DATEADD('HOUR', 10, CURRENT_TIMESTAMP), 0, 2, 'SCHEDULED', 0),
 (3, 'BF214', 'LHR', 'JFK', DATEADD('HOUR', 30, CURRENT_TIMESTAMP), 0, 1, 'SCHEDULED', 0),
 (4, 'BF216', 'LHR', 'JFK', DATEADD('HOUR', 60, CURRENT_TIMESTAMP), 0, 9, 'SCHEDULED', 0),
 (5, 'BF300', 'LHR', 'BOS', DATEADD('HOUR', 8,  CURRENT_TIMESTAMP), 0, 4, 'SCHEDULED', 0),
 (6, 'BF120', 'LHR', 'DUB', DATEADD('HOUR', 3,  CURRENT_TIMESTAMP), 0, 5, 'SCHEDULED', 0);

INSERT INTO booking (id, record_locator, passenger_name, flight_number, tier, ticket_number) VALUES
 (1, 'K7QW2M', 'Amara Okafor',  'BF210', 'GOLD',     '9991000000001'),
 (2, 'P3RT8X', 'Tomas Reyes',   'BF210', 'NONE',     '9991000000002'),
 (3, 'Z9LM4C', 'Priya Nair',    'BF210', 'PLATINUM', '9991000000003'),
 (4, 'H2VB6N', 'Lena Fischer',  'BF210', 'NONE',     '9991000000004'),
 (5, 'D8FG1S', 'Oisin Kelly',   'BF120', 'SILVER',   '9991000000005');
