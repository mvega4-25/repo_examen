-- =====================================================================
-- Valhalla Fit - Datos de prueba (OPCIONAL, todos ficticios)
-- Ejecútalo DESPUÉS de valhallafit_mysql.sql si quieres ver la aplicación con datos.
-- =====================================================================

USE valhallafit;

INSERT INTO socio (rut, nombre_completo, telefono) VALUES ('11111111-1', 'Camila Rojas Soto', '912345678');
INSERT INTO socio (rut, nombre_completo, telefono) VALUES ('12345678-5', 'Matías Vera Díaz', '987654321');
INSERT INTO socio (rut, nombre_completo, telefono) VALUES ('9876543-3', 'Valentina Núñez Pérez', '956781234');

-- Plan Libre (id_tipo = 1): horario y dias_por_semana
INSERT INTO plan_contratado (codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, id_estado, horario, dias_por_semana, disciplina, clases_por_semana)
VALUES ('PL-0001', 1, '11111111-1', '2026-12-01', 3, 2, 'Mañana', 5, NULL, NULL);
INSERT INTO plan_contratado (codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, id_estado, horario, dias_por_semana, disciplina, clases_por_semana)
VALUES ('PL-0002', 1, '9876543-3', '2026-11-15', 6, 2, 'Todo el día', 7, NULL, NULL);

-- Plan Clases (id_tipo = 2): disciplina y clases_por_semana
INSERT INTO plan_contratado (codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, id_estado, horario, dias_por_semana, disciplina, clases_por_semana)
VALUES ('PC-0001', 2, '12345678-5', '2026-12-03', 2, 1, NULL, NULL, 'Yoga', 3);
INSERT INTO plan_contratado (codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, id_estado, horario, dias_por_semana, disciplina, clases_por_semana)
VALUES ('PC-0002', 2, '11111111-1', '2026-10-01', 1, 3, NULL, NULL, 'Spinning', 2);
