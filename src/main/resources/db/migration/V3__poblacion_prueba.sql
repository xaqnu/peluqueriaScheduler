

INSERT INTO usuarios (nombre, email, rol) VALUES
('María García', 'maria@test.com', 'PELUQUERO'),
('Carlos López', 'carlos@test.com', 'PELUQUERO'),
('Juan Pérez', 'juan@test.com', 'CLIENTE'),
('Admin', 'admin@test.com', 'ADMIN');

INSERT INTO credenciales (email, pass_hash) VALUES
('maria@test.com', '$2a$12$3rLhToa.Ib0PSYXa7t40Fui9nlOQDOYkFl97xrnQJyC7S4jyGOIaO'),
('carlos@test.com', '$2a$12$3rLhToa.Ib0PSYXa7t40Fui9nlOQDOYkFl97xrnQJyC7S4jyGOIaO'),
('juan@test.com', '$2a$12$3rLhToa.Ib0PSYXa7t40Fui9nlOQDOYkFl97xrnQJyC7S4jyGOIaO'),
('admin@test.com', '$2a$12$3rLhToa.Ib0PSYXa7t40Fui9nlOQDOYkFl97xrnQJyC7S4jyGOIaO');
-- config peluqueros
INSERT INTO peluquero_configuracion (peluquero_id, semanas_agenda_abierta) VALUES 
(1, 4), 
(2, 6);

-- horarios laborales maria lunes a viernes
INSERT INTO horarios_laborales (peluquero_id, dia_semana, hora_inicio, hora_fin) VALUES
(1, 1, '09:00', '18:00'),
(1, 2, '09:00', '18:00'),
(1, 3, '09:00', '18:00'),
(1, 4, '09:00', '18:00'),
(1, 5, '09:00', '18:00');

-- horarios laborales carlos lunes a sabado
INSERT INTO horarios_laborales (peluquero_id, dia_semana, hora_inicio, hora_fin) VALUES
(2, 1, '10:00', '19:00'),
(2, 2, '10:00', '19:00'),
(2, 3, '10:00', '19:00'),
(2, 4, '10:00', '19:00'),
(2, 5, '10:00', '19:00'),
(2, 6, '10:00', '15:00');

-- tipos de servicio
INSERT INTO tipos_servicio (nombre, duracion_minutos) VALUES
('Corte', 30),
('Tinte', 90),
('Barba', 20);

-- Citas de María para la semana actual (Martes y Jueves)
INSERT INTO citas (cliente_id, peluquero_id, tipo_servicio, timestamp_inicio, estado) VALUES
(3, 1, 'Corte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '1 day 10:00:00', 'CONFIRMADA'),
(3, 1, 'Tinte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '1 day 12:00:00', 'CANCELADA'),
(3, 1, 'Barba', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '3 days 09:30:00', 'CONFIRMADA'),
(3, 1, 'Corte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '3 days 15:00:00', 'PENDIENTE');

-- Citas de Carlos para esta semana (Martes, Miércoles y Viernes)
INSERT INTO citas (cliente_id, peluquero_id, tipo_servicio, timestamp_inicio, estado) VALUES
(3, 2, 'Tinte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '1 day 10:00:00', 'CONFIRMADA'),
(3, 2, 'Corte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '2 days 14:00:00', 'CONFIRMADA'),
(3, 2, 'Barba', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '4 days 11:00:00', 'PENDIENTE');

-- CASOS LÍMITE (Para la semana que viene: lunes, martes, miércoles y jueves)

-- Caso 1: Cita justo al inicio de la jornada (Lunes de la semana que viene a las 09:00)
INSERT INTO citas (cliente_id, peluquero_id, tipo_servicio, timestamp_inicio, estado) VALUES
(3, 1, 'Corte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '7 days 09:00:00', 'CONFIRMADA');

-- Caso 2: Cita justo al final de la jornada (Martes de la semana que viene a las 17:30)
INSERT INTO citas (cliente_id, peluquero_id, tipo_servicio, timestamp_inicio, estado) VALUES
(3, 1, 'Corte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '8 days 17:30:00', 'CONFIRMADA');

-- Caso 3: Citas consecutivas sin hueco entre ellas (Miércoles de la semana que viene)
INSERT INTO citas (cliente_id, peluquero_id, tipo_servicio, timestamp_inicio, estado) VALUES
(3, 1, 'Corte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '9 days 10:00:00', 'CONFIRMADA'),
(3, 1, 'Corte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '9 days 10:30:00', 'CONFIRMADA');

-- Caso 5: Cita única en el día para verificar límites (Jueves de la semana que viene)
INSERT INTO citas (cliente_id, peluquero_id, tipo_servicio, timestamp_inicio, estado) VALUES
(3, 1, 'Tinte', DATE_TRUNC('week', CURRENT_DATE) + INTERVAL '10 days 11:00:00', 'CONFIRMADA');