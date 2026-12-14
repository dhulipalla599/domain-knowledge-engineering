-- Route R-0412 out of the fictional Northgate delivery station, driven by driver DRV-17.
INSERT INTO delivery (id, tracking_number, route_id, driver_id, recipient_name, address_line, postcode,
                      latitude, longitude, signature_required, age_restricted, safe_place_allowed,
                      status, attempts, max_attempts, version)
VALUES
 ('DLV-1001', 'NG4412000187', 'R-0412', 'DRV-17', 'Priya Raman',  '14 Alder Close',      'NG1 4AB', 52.95410, -1.15500, FALSE, FALSE, TRUE,  'OUT_FOR_DELIVERY', 0, 3, 0),
 ('DLV-1002', 'NG4412000188', 'R-0412', 'DRV-17', 'Tom Okafor',   '3 Mill Lane',         'NG1 5CD', 52.95620, -1.15120, TRUE,  FALSE, FALSE, 'OUT_FOR_DELIVERY', 0, 3, 0),
 ('DLV-1003', 'NG4412000189', 'R-0412', 'DRV-17', 'Hana Kowalski','Flat 2, 88 Kings Rd', 'NG1 6EF', 52.95890, -1.14870, FALSE, TRUE,  FALSE, 'OUT_FOR_DELIVERY', 0, 3, 0),
 ('DLV-1004', 'NG4412000190', 'R-0412', 'DRV-17', 'Luis Moreno',  '27 Orchard Way',      'NG1 7GH', 52.96050, -1.14530, FALSE, FALSE, TRUE,  'ATTEMPTED',        2, 3, 0),
 ('DLV-1005', 'NG4412000191', 'R-0412', 'DRV-17', 'Ada Brennan',  '5 Station Street',    'NG1 8JK', 52.96210, -1.14200, FALSE, FALSE, FALSE, 'ASSIGNED',         0, 3, 0);
