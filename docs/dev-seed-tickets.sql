-- dev-seed-tickets.sql
-- NOT a migration. Do not put this in db/migration. Run by hand against a DEV database only:
--     mariadb -u ticketadmin -p ticketsystem < dev-seed-tickets.sql
-- Assumes dev-seed.sql has already been run (user ids 1-7 and 10).
--
-- Safe to re-run: every ticket is inserted with an explicit id and ON DUPLICATE KEY UPDATE
-- restores the row to the state below, including its UTC timestamps.
-- All names/descriptions respect the API limits (100 / 250 chars) and allowed
-- status/priority/type values from V1__init.sql.

INSERT INTO tickets
    (id, name, description, status, priority, type, uploaded_by, assignee_id, created_at, updated_at, version)
VALUES
    (1, 'Fan noise', 'Loud fan on rack 3 in the server room', 'open', 'high', 'hardware',
        5, 7, UTC_TIMESTAMP(6) - INTERVAL 42 DAY, UTC_TIMESTAMP(6) - INTERVAL 42 DAY, 0),
    (2, 'Printer paper jam', 'Repeated paper jams on the second-floor laser printer', 'in_progress', 'low', 'hardware',
        4, 6, UTC_TIMESTAMP(6) - INTERVAL 40 DAY, UTC_TIMESTAMP(6) - INTERVAL 38 DAY, 0),
    (3, 'VPN drops during calls', 'VPN tunnel disconnects every 10-15 minutes on home Wi-Fi', 'closed', 'moderate', 'software',
        4, 5, UTC_TIMESTAMP(6) - INTERVAL 38 DAY, UTC_TIMESTAMP(6) - INTERVAL 35 DAY, 0),
    (4, 'Radiator cold in meeting room', 'Radiator in the small meeting room never heats up', 'open', 'moderate', 'thermal',
        7, 6, UTC_TIMESTAMP(6) - INTERVAL 36 DAY, UTC_TIMESTAMP(6) - INTERVAL 36 DAY, 0),
    (5, 'Keyboard keys sticking', 'Several keys on the reception desk keyboard stick after typing', 'closed', 'low', 'hardware',
        4, 6, UTC_TIMESTAMP(6) - INTERVAL 34 DAY, UTC_TIMESTAMP(6) - INTERVAL 30 DAY, 0),
    (6, 'Slow ticket dashboard', 'Ticket list takes over 10 seconds to load with 100+ tickets', 'in_progress', 'high', 'software',
        3, 5, UTC_TIMESTAMP(6) - INTERVAL 31 DAY, UTC_TIMESTAMP(6) - INTERVAL 28 DAY, 0),
    (7, 'Air conditioning too cold', 'Open office AC is set too low in the afternoon', 'closed', 'low', 'thermal',
        6, 7, UTC_TIMESTAMP(6) - INTERVAL 29 DAY, UTC_TIMESTAMP(6) - INTERVAL 27 DAY, 0),
    (8, 'Laptop battery swollen', 'Company laptop battery is bulging and needs replacement', 'closed', 'critical', 'hardware',
        2, 5, UTC_TIMESTAMP(6) - INTERVAL 27 DAY, UTC_TIMESTAMP(6) - INTERVAL 25 DAY, 0),
    (9, 'Missing email signature', 'New hires need the standard email signature installed', 'open', 'low', 'software',
        3, 5, UTC_TIMESTAMP(6) - INTERVAL 25 DAY, UTC_TIMESTAMP(6) - INTERVAL 25 DAY, 0),
    (10, 'Warehouse heater clicking', 'Heater near loading bay 2 makes a clicking noise on startup', 'in_progress', 'moderate', 'thermal',
        2, 6, UTC_TIMESTAMP(6) - INTERVAL 23 DAY, UTC_TIMESTAMP(6) - INTERVAL 20 DAY, 0),
    (11, 'Monitor flickers', 'External display flickers when connected over HDMI', 'open', 'moderate', 'hardware',
        10, 1, UTC_TIMESTAMP(6) - INTERVAL 21 DAY, UTC_TIMESTAMP(6) - INTERVAL 21 DAY, 0),
    (12, 'Broken login after password reset', 'Account cannot log in after an admin password reset', 'closed', 'high', 'software',
        7, 5, UTC_TIMESTAMP(6) - INTERVAL 19 DAY, UTC_TIMESTAMP(6) - INTERVAL 17 DAY, 0),
    (13, 'Server room overheating', 'Temperature alert triggered on rack 1 overnight', 'closed', 'critical', 'thermal',
        1, 1, UTC_TIMESTAMP(6) - INTERVAL 17 DAY, UTC_TIMESTAMP(6) - INTERVAL 16 DAY, 0),
    (14, 'Broken barcode scanner', 'Warehouse scanner 4 fails to read labels', 'in_progress', 'high', 'hardware',
        6, 6, UTC_TIMESTAMP(6) - INTERVAL 15 DAY, UTC_TIMESTAMP(6) - INTERVAL 12 DAY, 0),
    (15, 'Spreadsheet macro error', 'Monthly report macro fails on the summary sheet', 'open', 'low', 'software',
        3, 5, UTC_TIMESTAMP(6) - INTERVAL 13 DAY, UTC_TIMESTAMP(6) - INTERVAL 13 DAY, 0),
    (16, 'Cold draft by entrance', 'Front door seal lets cold air into the lobby', 'open', 'moderate', 'thermal',
        4, 7, UTC_TIMESTAMP(6) - INTERVAL 11 DAY, UTC_TIMESTAMP(6) - INTERVAL 11 DAY, 0),
    (17, 'Docking station not charging', 'USB-C dock stops charging laptops after standby', 'in_progress', 'moderate', 'hardware',
        10, 1, UTC_TIMESTAMP(6) - INTERVAL 9 DAY, UTC_TIMESTAMP(6) - INTERVAL 7 DAY, 0),
    (18, 'Browser certificate warning', 'Internal tools show an untrusted certificate warning', 'closed', 'high', 'software',
        7, 1, UTC_TIMESTAMP(6) - INTERVAL 8 DAY, UTC_TIMESTAMP(6) - INTERVAL 6 DAY, 0),
    (19, 'Meeting room projector overheats', 'Projector shuts down after 20 minutes of use', 'open', 'high', 'thermal',
        3, 7, UTC_TIMESTAMP(6) - INTERVAL 6 DAY, UTC_TIMESTAMP(6) - INTERVAL 6 DAY, 0),
    (20, 'Network share access denied', 'Area managers cannot write to the shared folder', 'open', 'critical', 'software',
        10, 5, UTC_TIMESTAMP(6) - INTERVAL 5 DAY, UTC_TIMESTAMP(6) - INTERVAL 5 DAY, 0),
    (21, 'Forklift battery charger fault', 'Charger 3 in the warehouse shows a red error light', 'in_progress', 'critical', 'hardware',
        2, 6, UTC_TIMESTAMP(6) - INTERVAL 4 DAY, UTC_TIMESTAMP(6) - INTERVAL 2 DAY, 0),
    (22, 'Office thermostat unresponsive', 'Thermostat on floor 2 does not react to adjustments', 'open', 'low', 'thermal',
        4, 7, UTC_TIMESTAMP(6) - INTERVAL 3 DAY, UTC_TIMESTAMP(6) - INTERVAL 3 DAY, 0),
    (23, 'Slack notifications missing', 'Desktop client stops showing notifications', 'open', 'low', 'software',
        6, 5, UTC_TIMESTAMP(6) - INTERVAL 2 DAY, UTC_TIMESTAMP(6) - INTERVAL 2 DAY, 0),
    (24, 'Backup job failed', 'Nightly database backup failed with a disk full error', 'in_progress', 'critical', 'software',
        1, 1, UTC_TIMESTAMP(6) - INTERVAL 1 DAY, UTC_TIMESTAMP(6) - INTERVAL 4 HOUR, 0),
    (25, 'Headset microphone muted', 'Headset microphone stays muted on calls', 'closed', 'low', 'hardware',
        10, 6, UTC_TIMESTAMP(6) - INTERVAL 20 HOUR, UTC_TIMESTAMP(6) - INTERVAL 10 HOUR, 0)
ON DUPLICATE KEY UPDATE
    name        = VALUES(name),
    description = VALUES(description),
    status      = VALUES(status),
    priority    = VALUES(priority),
    type        = VALUES(type),
    uploaded_by = VALUES(uploaded_by),
    assignee_id = VALUES(assignee_id),
    created_at  = VALUES(created_at),
    updated_at  = VALUES(updated_at),
    version     = VALUES(version);

-- Sanity check: should list 25 rows.
SELECT id, status, priority, type, uploaded_by, assignee_id FROM tickets ORDER BY id;
