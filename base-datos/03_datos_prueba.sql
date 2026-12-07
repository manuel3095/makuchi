-- 03_datos_prueba.sql – Datos de ejemplo para pruebas (no son datos reales de la tienda)
USE makuchi;
SET NAMES utf8mb4;

INSERT INTO usuario (nombre, usuario, contrasena_hash, rol) VALUES
 ('Leiner Cataño', 'admin', '$2a$10$EJEMPLO.HASH.BCRYPT.NO.REAL.000000000000000000000000', 'ADMINISTRADOR'),
 ('Colaborador 1', 'vendedor1', '$2a$10$EJEMPLO.HASH.BCRYPT.NO.REAL.111111111111111111111111', 'VENDEDOR'),
 ('Colaborador 2', 'vendedor2', '$2a$10$EJEMPLO.HASH.BCRYPT.NO.REAL.222222222222222222222222', 'VENDEDOR');

INSERT INTO categoria (nombre) VALUES ('Víveres'), ('Lácteos'), ('Bebidas'), ('Aseo');

INSERT INTO producto (id_categoria, codigo_barras, nombre, unidad_venta, costo, precio_venta, existencia, existencia_minima, fecha_vencimiento) VALUES
 (1, '7702001000011', 'Arroz Diana 500 g', 'UNIDAD', 2600, 3200, 30, 10, NULL),
 (2, NULL, 'Queso costeño', 'LIBRA', 7000, 9000, 12, 3, '2025-12-20'),
 (3, '7702002000022', 'Gaseosa 1,5 L', 'UNIDAD', 4100, 5100, 24, 6, '2026-03-01'),
 (2, '7702003000033', 'Leche 1 L', 'UNIDAD', 3800, 4600, 12, 6, '2025-12-12'),
 (4, '7702004000044', 'Jabón de barra', 'UNIDAD', 1800, 2500, 20, 5, NULL);

INSERT INTO cliente (nombre, apodo, telefono, direccion, cupo) VALUES
 ('Rosa Pérez', 'La del 12', '3005550000', 'Calle 12', 150000),
 ('Luis Gómez', NULL, '3015550001', 'Carrera 7', 100000);

INSERT INTO proveedor (nombre, telefono, dias_credito) VALUES
 ('Distribuidora Costa', '3000000000', 15), ('Lácteos del Caribe', '3010000000', 0);

-- Apertura de caja del día
INSERT INTO cierre_caja (fecha, hora_apertura, base, id_usuario) VALUES ('2025-12-05', '2025-12-05 07:00:00', 100000, 1);

-- Venta 1: arroz x2 y gaseosa, pagada con efectivo y Nequi
INSERT INTO venta (fecha, total, id_usuario, id_cierre) VALUES ('2025-12-05 08:40:00', 11500, 2, 1);
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (1, 1, 2, 3200), (1, 3, 1, 5100);
INSERT INTO pago_venta (id_venta, medio_pago, valor, valor_recibido, numero_comprobante) VALUES
 (1, 'EFECTIVO', 6500, 10000, NULL), (1, 'NEQUI', 5000, NULL, 'M123456');
UPDATE producto SET existencia = existencia - 2 WHERE id_producto = 1;
UPDATE producto SET existencia = existencia - 1 WHERE id_producto = 3;

-- Venta 2: queso 1,5 libras, pasada a fiado de Rosa Pérez
INSERT INTO venta (fecha, total, id_usuario, id_cierre) VALUES ('2025-12-05 09:10:00', 13500, 2, 1);
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (2, 2, 1.5, 9000);
INSERT INTO fiado (id_cliente, id_venta, fecha, valor, id_usuario) VALUES (1, 2, '2025-12-05 09:10:00', 13500, 2);
UPDATE producto SET existencia = existencia - 1.5 WHERE id_producto = 2;
UPDATE cliente SET saldo = saldo + 13500 WHERE id_cliente = 1;

-- Abono de Rosa Pérez por Nequi
INSERT INTO abono (id_cliente, fecha, valor, medio_pago, numero_comprobante, id_usuario) VALUES (1, '2025-12-05 17:00:00', 5000, 'NEQUI', 'M654321', 1);
UPDATE cliente SET saldo = saldo - 5000 WHERE id_cliente = 1;

-- Fiado que supera el cupo de Luis Gómez: queda pendiente de autorización
INSERT INTO fiado (id_cliente, fecha, valor, estado, id_usuario) VALUES (2, '2025-12-05 18:00:00', 120000, 'PENDIENTE', 3);

-- Compra a crédito y pago parcial en efectivo
INSERT INTO compra (id_proveedor, fecha, numero_factura, condicion, total, fecha_vencimiento, saldo_pendiente, id_usuario) VALUES (1, '2025-12-05', 'FC-1001', 'CREDITO', 52000, '2025-12-20', 52000, 1);
INSERT INTO detalle_compra (id_compra, id_producto, cantidad, costo_unitario) VALUES (1, 1, 20, 2600);
UPDATE producto SET existencia = existencia + 20 WHERE id_producto = 1;
INSERT INTO pago_proveedor (id_compra, fecha, valor, medio_pago, id_usuario) VALUES (1, '2025-12-05', 10000, 'EFECTIVO', 1);
UPDATE compra SET saldo_pendiente = saldo_pendiente - 10000 WHERE id_compra = 1;

-- Gasto en efectivo y ajuste de inventario
INSERT INTO gasto (fecha, categoria, descripcion, valor, medio_pago, id_cierre, id_usuario) VALUES ('2025-12-05', 'Transporte', 'Domicilio de mercancía', 3000, 'EFECTIVO', 1, 1);
INSERT INTO ajuste_inventario (id_producto, tipo, cantidad, motivo, id_usuario) VALUES (4, 'VENCIMIENTO', -2, 'Leche vencida', 1);
UPDATE producto SET existencia = existencia - 2 WHERE id_producto = 4;

-- Cierre de caja: efectivo de ventas (6.500) más abonos en efectivo (0)
UPDATE cierre_caja SET hora_cierre = '2025-12-05 21:00:00', total_efectivo = 6500, total_nequi = 10000, total_daviplata = 0, contado = 93500 WHERE id_cierre = 1;
