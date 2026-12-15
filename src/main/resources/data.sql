DELETE FROM lecturas;
DELETE FROM sensors;
DELETE FROM produccion;
DELETE FROM parcela;

ALTER TABLE lecturas AUTO_INCREMENT = 1;
ALTER TABLE sensors AUTO_INCREMENT = 1;
ALTER TABLE produccion AUTO_INCREMENT = 1;
ALTER TABLE parcela AUTO_INCREMENT = 1;

INSERT INTO parcela (nombre, ubicacion, superficie, tipo_cultivo) VALUES
                                                                      ('El Puntal', 'Cuevas del Almanzora', 12.50, 'OLIVAR'),
                                                                      ('Los Llanos', 'Vera', 8.20, 'CITRICOS'),
                                                                      ('La Rambla', 'Huércal-Overa', 15.00, 'ALMENDRO'),
                                                                      ('Las Vegas', 'Pulpí', 6.40, 'TOMATES'),
                                                                      ('El Cabezo', 'Garrucha', 9.75, 'PISTACHO'),
                                                                      ('La Ballabona', 'Antas', 4.10, 'VINEDO');

INSERT INTO produccion (producto, cantidad_kg, fecha_recoleccion, calidad, parcela_id) VALUES
                                                                                           ('ACEITUNA', 18500.0, '2025-11-18', 'EXTRA', 1),
                                                                                           ('NARANJA', 14200.0, '2026-02-10', 'PRIMERA', 2),
                                                                                           ('ALMENDRA', 5300.0, '2025-09-22', 'EXTRA', 3),
                                                                                           ('TOMATE', 22400.0, '2026-05-14', 'PRIMERA', 4),
                                                                                           ('PISTACHO', 3100.0, '2025-09-05', 'EXTRA', 5),
                                                                                           ('UVA', 9400.0, '2026-09-12', 'EXTRA', 6);

INSERT INTO sensors (codigo, name, model, tipo_sensor, unidad_medida, estado, fecha_instalacion, latitud, longitud, parcela_id, creado_en, actualizado_en) VALUES
                                                                                                                                                               ('SEN-TEMP-01', 'Sensor Temp Norte', 'TH-200', 'TEMPERATURA', '°C', 'ACTIVO', '2026-10-01', 37.245100, -1.784200, 1, '2026-10-01 00:00:00', '2026-10-01 00:00:00'),
                                                                                                                                                               ('SEN-TEMP-02', 'Sensor Temp Viñedo', 'TH-200', 'TEMPERATURA', '°C', 'ACTIVO', '2026-10-01', 37.248900, -1.791500, 6, '2026-10-01 00:00:00', '2026-10-01 00:00:00'),
                                                                                                                                                               ('SEN-HUM-01', 'Sensor Humedad Norte', 'HS-450', 'HUMEDAD', '%', 'ACTIVO', '2026-10-01', 37.245500, -1.784800, 1, '2026-10-01 00:00:00', '2026-10-01 00:00:00'),
                                                                                                                                                               ('SEN-HUM-02', 'Sensor Humedad Viñedo', 'HS-450', 'HUMEDAD', '%', 'ACTIVO', '2026-10-01', 37.249200, -1.791800, 6, '2026-10-01 00:00:00', '2026-10-01 00:00:00');

INSERT INTO lecturas (sensor_id, fecha_hora, valor)
SELECT
    s.id,
    TIMESTAMPADD(HOUR, n.num, '2026-10-01 00:00:00'),
    CASE
        WHEN MOD(n.num + s.id * 29, 89) = 0 THEN
            CASE WHEN s.tipo_sensor = 'TEMPERATURA' THEN 60.00 ELSE 99.50 END
        WHEN MOD(n.num + s.id * 47, 127) = 0 THEN
            CASE WHEN s.tipo_sensor = 'TEMPERATURA' THEN -10.50 ELSE -2.00 END
        ELSE
            CASE s.tipo_sensor
                WHEN 'TEMPERATURA' THEN ROUND(
                        16.5 + 8.0 * SIN(2 * PI() * (MOD(n.num, 24) - 9) / 24) + (RAND() - 0.5) * 1.2,
                        2
                                        )
                WHEN 'HUMEDAD' THEN ROUND(
                        32.5 - 7.0 * SIN(2 * PI() * (MOD(n.num, 24) - 9) / 24) + (RAND() - 0.5) * 3.0,
                        2
                                    )
                ELSE ROUND(20.0 + (RAND() - 0.5) * 2.0, 2)
                END
        END
FROM (
         SELECT u.x + d.x * 10 + c.x * 100 AS num
         FROM (
                  SELECT 0 AS x UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
                  UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
              ) u
                  CROSS JOIN (
             SELECT 0 AS x UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
             UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
         ) d
                  CROSS JOIN (
             SELECT 0 AS x UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
             UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
         ) c
     ) n
         CROSS JOIN sensors s
WHERE n.num < 250;