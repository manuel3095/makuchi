-- makuchi_tidb.sql – Base de datos de MAKUCHI para TiDB Cloud Starter (compatible con MySQL).
-- Archivo generado con generar_tidb.py; no lo edite a mano.

-- 01_estructura.sql – Base de datos del sistema MAKUCHI, tienda La Gran Parada (modelo físico v1.2)
-- Motor: MySQL 8 (InnoDB, utf8mb4). Elaborado por Manuel José Passo Pacheco, 2025.
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS makuchi CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE makuchi;

-- Usuarios del sistema. Implementa la herencia Usuario–Administrador–Vendedor con la columna rol.
CREATE TABLE usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  usuario VARCHAR(30) NOT NULL,
  contrasena_hash VARCHAR(255) NOT NULL,
  rol ENUM('ADMINISTRADOR','VENDEDOR') NOT NULL,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id_usuario),
  UNIQUE KEY uq_usuario_usuario (usuario)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Vecinos que compran fiado.
CREATE TABLE cliente (
  id_cliente INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  apodo VARCHAR(50) NULL,
  telefono VARCHAR(20) NULL,
  direccion VARCHAR(150) NULL,
  cupo DECIMAL(12,2) NOT NULL,
  saldo DECIMAL(12,2) NOT NULL DEFAULT 0,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id_cliente),
  UNIQUE KEY uq_cliente_telefono (telefono),
  CONSTRAINT ck_cliente_cupo CHECK (cupo >= 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Categorías de productos.
CREATE TABLE categoria (
  id_categoria INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(60) NOT NULL,
  PRIMARY KEY (id_categoria),
  UNIQUE KEY uq_categoria_nombre (nombre)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Productos que vende la tienda.
CREATE TABLE producto (
  id_producto INT NOT NULL AUTO_INCREMENT,
  id_categoria INT NOT NULL,
  codigo_barras VARCHAR(30) NULL,
  nombre VARCHAR(120) NOT NULL,
  unidad_venta ENUM('UNIDAD','KILOGRAMO','LIBRA','GRAMO') NOT NULL DEFAULT 'UNIDAD',
  costo DECIMAL(12,2) NOT NULL DEFAULT 0,
  precio_venta DECIMAL(12,2) NOT NULL,
  existencia DECIMAL(12,3) NOT NULL DEFAULT 0,
  existencia_minima DECIMAL(12,3) NOT NULL DEFAULT 0,
  fecha_vencimiento DATE NULL,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id_producto),
  UNIQUE KEY uq_producto_codigo_barras (codigo_barras),
  CONSTRAINT fk_producto_id_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Apertura y cierre diario de la caja.
CREATE TABLE cierre_caja (
  id_cierre INT NOT NULL AUTO_INCREMENT,
  fecha DATE NOT NULL,
  hora_apertura DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  hora_cierre DATETIME NULL,
  base DECIMAL(12,2) NOT NULL DEFAULT 100000,
  total_efectivo DECIMAL(12,2) NOT NULL DEFAULT 0,
  total_nequi DECIMAL(12,2) NOT NULL DEFAULT 0,
  total_daviplata DECIMAL(12,2) NOT NULL DEFAULT 0,
  contado DECIMAL(12,2) NULL,
  observacion VARCHAR(255) NULL,
  id_usuario INT NOT NULL,
  PRIMARY KEY (id_cierre),
  UNIQUE KEY uq_cierre_caja_fecha (fecha),
  CONSTRAINT fk_cierre_caja_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Ventas de contado; sus pagos se registran en pago_venta.
CREATE TABLE venta (
  id_venta INT NOT NULL AUTO_INCREMENT,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  total DECIMAL(12,2) NOT NULL,
  estado ENUM('VIGENTE','ANULADO') NOT NULL DEFAULT 'VIGENTE',
  motivo_anulacion VARCHAR(255) NULL,
  id_usuario INT NOT NULL,
  id_cierre INT NULL,
  PRIMARY KEY (id_venta),
  CONSTRAINT fk_venta_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_venta_id_cierre FOREIGN KEY (id_cierre) REFERENCES cierre_caja (id_cierre) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_venta_valor CHECK (total > 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Productos de cada venta.
CREATE TABLE detalle_venta (
  id_detalle_venta INT NOT NULL AUTO_INCREMENT,
  id_venta INT NOT NULL,
  id_producto INT NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  precio_unitario DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id_detalle_venta),
  CONSTRAINT fk_detalle_venta_id_venta FOREIGN KEY (id_venta) REFERENCES venta (id_venta) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_detalle_venta_id_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_detalle_venta_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Pagos de cada venta; permite combinar medios de pago (cambio 2 y 3 de la validación).
CREATE TABLE pago_venta (
  id_pago_venta INT NOT NULL AUTO_INCREMENT,
  id_venta INT NOT NULL,
  medio_pago ENUM('EFECTIVO','NEQUI','DAVIPLATA') NOT NULL,
  valor DECIMAL(12,2) NOT NULL,
  valor_recibido DECIMAL(12,2) NULL,
  numero_comprobante VARCHAR(40) NULL,
  PRIMARY KEY (id_pago_venta),
  CONSTRAINT fk_pago_venta_id_venta FOREIGN KEY (id_venta) REFERENCES venta (id_venta) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_pago_venta_valor CHECK (valor > 0),
  CONSTRAINT ck_pago_venta_recibido CHECK (valor_recibido IS NULL OR (medio_pago = 'EFECTIVO' AND valor_recibido >= valor))
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Compras a crédito de los clientes (subclase Fiado).
CREATE TABLE fiado (
  id_fiado INT NOT NULL AUTO_INCREMENT,
  id_cliente INT NOT NULL,
  id_venta INT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  valor DECIMAL(12,2) NOT NULL,
  autorizado_sobre_cupo TINYINT(1) NOT NULL DEFAULT 0,
  id_autorizador INT NULL,
  estado ENUM('PENDIENTE','VIGENTE','RECHAZADO','ANULADO') NOT NULL DEFAULT 'VIGENTE',
  motivo_anulacion VARCHAR(255) NULL,
  id_usuario INT NOT NULL,
  PRIMARY KEY (id_fiado),
  UNIQUE KEY uq_fiado_id_venta (id_venta),
  CONSTRAINT fk_fiado_id_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_fiado_id_venta FOREIGN KEY (id_venta) REFERENCES venta (id_venta) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_fiado_id_autorizador FOREIGN KEY (id_autorizador) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_fiado_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_fiado_valor CHECK (valor > 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Pagos de los clientes a su deuda (subclase Abono).
CREATE TABLE abono (
  id_abono INT NOT NULL AUTO_INCREMENT,
  id_cliente INT NOT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  valor DECIMAL(12,2) NOT NULL,
  medio_pago ENUM('EFECTIVO','NEQUI','DAVIPLATA') NOT NULL,
  numero_comprobante VARCHAR(40) NULL,
  estado ENUM('VIGENTE','ANULADO') NOT NULL DEFAULT 'VIGENTE',
  motivo_anulacion VARCHAR(255) NULL,
  id_usuario INT NOT NULL,
  PRIMARY KEY (id_abono),
  CONSTRAINT fk_abono_id_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_abono_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_abono_valor CHECK (valor > 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Existencias iniciales y ajustes.
CREATE TABLE ajuste_inventario (
  id_ajuste INT NOT NULL AUTO_INCREMENT,
  id_producto INT NOT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  tipo ENUM('INICIAL','CONTEO','DANO','VENCIMIENTO') NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  motivo VARCHAR(255) NULL,
  id_usuario INT NOT NULL,
  PRIMARY KEY (id_ajuste),
  CONSTRAINT fk_ajuste_inventario_id_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_ajuste_inventario_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Proveedores y preventistas.
CREATE TABLE proveedor (
  id_proveedor INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  telefono VARCHAR(20) NULL,
  dias_credito INT NOT NULL DEFAULT 0,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id_proveedor)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Compras a proveedores.
CREATE TABLE compra (
  id_compra INT NOT NULL AUTO_INCREMENT,
  id_proveedor INT NOT NULL,
  fecha DATE NOT NULL,
  numero_factura VARCHAR(30) NULL,
  condicion ENUM('CONTADO','CREDITO') NOT NULL,
  total DECIMAL(12,2) NOT NULL,
  fecha_vencimiento DATE NULL,
  saldo_pendiente DECIMAL(12,2) NOT NULL DEFAULT 0,
  id_usuario INT NOT NULL,
  PRIMARY KEY (id_compra),
  CONSTRAINT fk_compra_id_proveedor FOREIGN KEY (id_proveedor) REFERENCES proveedor (id_proveedor) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_compra_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Productos de cada compra.
CREATE TABLE detalle_compra (
  id_detalle_compra INT NOT NULL AUTO_INCREMENT,
  id_compra INT NOT NULL,
  id_producto INT NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  costo_unitario DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id_detalle_compra),
  CONSTRAINT fk_detalle_compra_id_compra FOREIGN KEY (id_compra) REFERENCES compra (id_compra) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_detalle_compra_id_producto FOREIGN KEY (id_producto) REFERENCES producto (id_producto) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_detalle_compra_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Pagos de compras a crédito.
CREATE TABLE pago_proveedor (
  id_pago INT NOT NULL AUTO_INCREMENT,
  id_compra INT NOT NULL,
  fecha DATE NOT NULL,
  valor DECIMAL(12,2) NOT NULL,
  medio_pago ENUM('EFECTIVO','NEQUI','DAVIPLATA') NOT NULL,
  id_usuario INT NOT NULL,
  PRIMARY KEY (id_pago),
  CONSTRAINT fk_pago_proveedor_id_compra FOREIGN KEY (id_compra) REFERENCES compra (id_compra) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_pago_proveedor_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_pago_proveedor_valor CHECK (valor > 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Gastos del negocio.
CREATE TABLE gasto (
  id_gasto INT NOT NULL AUTO_INCREMENT,
  fecha DATE NOT NULL,
  categoria VARCHAR(60) NOT NULL,
  descripcion VARCHAR(200) NULL,
  valor DECIMAL(12,2) NOT NULL,
  medio_pago ENUM('EFECTIVO','NEQUI','DAVIPLATA') NOT NULL,
  id_cierre INT NULL,
  id_usuario INT NOT NULL,
  PRIMARY KEY (id_gasto),
  CONSTRAINT fk_gasto_id_cierre FOREIGN KEY (id_cierre) REFERENCES cierre_caja (id_cierre) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_gasto_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT ck_gasto_valor CHECK (valor > 0)
) ENGINE=InnoDB AUTO_ID_CACHE=1;

-- Vistas de valores derivados (normalización: no se almacenan subtotales ni diferencias)
CREATE VIEW v_detalle_venta AS SELECT d.*, ROUND(d.cantidad * d.precio_unitario, 2) AS subtotal FROM detalle_venta d;
CREATE VIEW v_detalle_compra AS SELECT d.*, ROUND(d.cantidad * d.costo_unitario, 2) AS subtotal FROM detalle_compra d;
-- Efectivo esperado = base + ventas y abonos en efectivo - gastos en efectivo del cierre - pagos a proveedores en efectivo del día
CREATE VIEW v_cierre_caja AS SELECT c.*, c.base + c.total_efectivo - COALESCE((SELECT SUM(g.valor) FROM gasto g WHERE g.id_cierre = c.id_cierre AND g.medio_pago = 'EFECTIVO'), 0) - COALESCE((SELECT SUM(p.valor) FROM pago_proveedor p WHERE p.fecha = c.fecha AND p.medio_pago = 'EFECTIVO'), 0) AS esperado_efectivo,
  c.contado - (c.base + c.total_efectivo - COALESCE((SELECT SUM(g.valor) FROM gasto g WHERE g.id_cierre = c.id_cierre AND g.medio_pago = 'EFECTIVO'), 0) - COALESCE((SELECT SUM(p.valor) FROM pago_proveedor p WHERE p.fecha = c.fecha AND p.medio_pago = 'EFECTIVO'), 0)) AS diferencia FROM cierre_caja c;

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
