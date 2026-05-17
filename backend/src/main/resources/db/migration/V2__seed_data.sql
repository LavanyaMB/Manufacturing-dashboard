-- password for all users is: Admin@123
INSERT INTO users (email, password, first_name, last_name, role) VALUES
('admin@manufacturing.com',      '$2b$10$4jY2yUNR2wiQYTvpdvtJkOWYstaAzhYapyoSSlfGGuRFo1vWFI4sW', 'System', 'Admin',      'ADMIN'),
('supervisor@manufacturing.com', '$2b$10$4jY2yUNR2wiQYTvpdvtJkOWYstaAzhYapyoSSlfGGuRFo1vWFI4sW', 'Jane',   'Smith',      'SUPERVISOR'),
('operator@manufacturing.com',   '$2b$10$4jY2yUNR2wiQYTvpdvtJkOWYstaAzhYapyoSSlfGGuRFo1vWFI4sW', 'John',   'Operator',   'OPERATOR');

-- Seed machines
INSERT INTO machines (code, name, production_line, location, status) VALUES
('MCH-001', 'CNC Milling Machine A',  'Line 1', 'Bay A - Slot 1', 'RUNNING'),
('MCH-002', 'PCB Drill Press B',      'Line 1', 'Bay A - Slot 2', 'RUNNING'),
('MCH-003', 'SMT Pick & Place',       'Line 2', 'Bay B - Slot 1', 'RUNNING'),
('MCH-004', 'Wave Soldering Unit',    'Line 2', 'Bay B - Slot 2', 'IDLE'),
('MCH-005', 'AOI Inspection System',  'Line 3', 'Bay C - Slot 1', 'RUNNING');

-- Seed alert thresholds
INSERT INTO alert_thresholds (machine_id, metric_type, min_value, max_value, severity)
SELECT m.id, 'TEMPERATURE', 50.0, 100.0, 'HIGH'     FROM machines m WHERE m.code = 'MCH-001';
INSERT INTO alert_thresholds (machine_id, metric_type, min_value, max_value, severity)
SELECT m.id, 'PRESSURE',    0.5,  8.0,   'MEDIUM'   FROM machines m WHERE m.code = 'MCH-001';
INSERT INTO alert_thresholds (machine_id, metric_type, min_value, max_value, severity)
SELECT m.id, 'RPM',         200.0,2500.0,'HIGH'     FROM machines m WHERE m.code = 'MCH-001';
INSERT INTO alert_thresholds (machine_id, metric_type, min_value, max_value, severity)
SELECT m.id, 'TEMPERATURE', 50.0, 100.0, 'HIGH'     FROM machines m WHERE m.code = 'MCH-002';
INSERT INTO alert_thresholds (machine_id, metric_type, min_value, max_value, severity)
SELECT m.id, 'TEMPERATURE', 50.0, 100.0, 'CRITICAL' FROM machines m WHERE m.code = 'MCH-003';