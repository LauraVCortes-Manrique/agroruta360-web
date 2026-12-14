-- =====================================================================
-- AgroRuta360 · Datos de prueba (nombres y correos ficticios)
-- =====================================================================
USE agroruta360;

INSERT INTO usuarios (nombre_completo, correo, rol, municipio) VALUES
    ('Gilberto Arango Ríos', 'gilberto.arango@correo.co', 'PRODUCTOR', 'Chinchiná'),
    ('Rosalba Giraldo Henao', 'rosalba.giraldo@correo.co', 'PRODUCTOR', 'Palestina'),
    ('Cooperativa de Caficultores de Manizales', 'compras@coopmanizales.co', 'COMPRADOR', 'Manizales'),
    ('Comercializadora La Plaza', 'pedidos@laplaza.co', 'COMPRADOR', 'Villamaría'),
    ('Jhonatan Ocampo Marín', 'jhonatan.ocampo@correo.co', 'TRANSPORTADOR', 'Neira');

INSERT INTO productos (codigo, nombre, categoria, precio_referencia_kg) VALUES
    ('PRD-001', 'Café pergamino seco', 'Café', 15800.00),
    ('PRD-014', 'Plátano hartón', 'Frutas', 2100.00),
    ('PRD-021', 'Aguacate Hass', 'Frutas', 6500.00),
    ('PRD-030', 'Mora de Castilla', 'Frutas', 4800.00);

INSERT INTO pedidos (codigo, id_productor, id_comprador, id_producto, cantidad_kg, precio_kg,
                     municipio_origen, municipio_destino, fecha_recogida, estado) VALUES
    ('PED-2026-0001', 1, 3, 1, 250.00, 15800.00, 'Chinchiná', 'Manizales', '2026-12-16', 'ASIGNADO'),
    ('PED-2026-0002', 2, 4, 2, 400.00, 2100.00, 'Palestina', 'Villamaría', '2026-12-17', 'PENDIENTE');
