-- 04_consultas_verificacion.sql – Consultas para comprobar los datos de prueba
USE makuchi;
SELECT 'Tablas' AS dato, COUNT(*) AS valor FROM information_schema.tables WHERE table_schema = 'makuchi' AND table_type = 'BASE TABLE'
UNION ALL SELECT 'Vistas', COUNT(*) FROM information_schema.views WHERE table_schema = 'makuchi'
UNION ALL SELECT 'Llaves foráneas', COUNT(*) FROM information_schema.referential_constraints WHERE constraint_schema = 'makuchi'
UNION ALL SELECT 'Restricciones CHECK', COUNT(*) FROM information_schema.check_constraints WHERE constraint_schema = 'makuchi'
UNION ALL SELECT 'Restricciones UNIQUE', COUNT(*) FROM information_schema.table_constraints WHERE constraint_schema = 'makuchi' AND constraint_type = 'UNIQUE';
SELECT nombre, cupo, saldo, cupo - saldo AS disponible FROM cliente;
SELECT id_detalle_venta, id_venta, cantidad, precio_unitario, subtotal FROM v_detalle_venta;
SELECT id_cierre, base, total_efectivo, esperado_efectivo, contado, diferencia FROM v_cierre_caja;
SELECT nombre, existencia, existencia_minima FROM producto WHERE existencia <= existencia_minima;
