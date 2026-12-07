-- 05_pruebas_restricciones.sql – Cada sentencia DEBE ser rechazada por una restricción
USE makuchi;
-- P1 PRIMARY KEY duplicada
INSERT INTO categoria (id_categoria, nombre) VALUES (1, 'Repetida');
-- P2 UNIQUE: nombre de usuario repetido
INSERT INTO usuario (nombre, usuario, contrasena_hash, rol) VALUES ('Otro', 'admin', 'x', 'VENDEDOR');
-- P3 FOREIGN KEY: producto con categoría inexistente
INSERT INTO producto (id_categoria, nombre, precio_venta) VALUES (99, 'Sin categoría', 1000);
-- P4 FOREIGN KEY ON DELETE RESTRICT: borrar una categoría con productos
DELETE FROM categoria WHERE id_categoria = 1;
-- P5 CHECK: cupo negativo
INSERT INTO cliente (nombre, cupo) VALUES ('Cupo negativo', -1);
-- P6 CHECK: cantidad cero en el detalle de venta
INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario) VALUES (1, 1, 0, 3200);
-- P7 CHECK: efectivo recibido menor que el valor pagado
INSERT INTO pago_venta (id_venta, medio_pago, valor, valor_recibido) VALUES (1, 'EFECTIVO', 5000, 2000);
-- P8 ENUM: medio de pago no permitido
INSERT INTO abono (id_cliente, valor, medio_pago, id_usuario) VALUES (1, 1000, 'TARJETA', 1);
-- P9 NOT NULL: venta sin usuario
INSERT INTO venta (total, id_usuario) VALUES (1000, NULL);
-- P10 UNIQUE: segunda apertura de caja el mismo día
INSERT INTO cierre_caja (fecha, id_usuario) VALUES ('2025-12-05', 1);
-- P11 UNIQUE: una misma venta pasada dos veces a fiado
INSERT INTO fiado (id_cliente, id_venta, valor, id_usuario) VALUES (2, 2, 13500, 2);
