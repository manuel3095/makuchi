-- 01_estructura.sql – Base de datos del sistema MAKUCHI, tienda La Gran Parada (modelo físico v1.2)
-- Motor: MySQL 8 (InnoDB, utf8mb4). Elaborado por Manuel José Passo Pacheco, 2025.
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS makuchi CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

-- Categorías de productos.
CREATE TABLE categoria (
  id_categoria INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(60) NOT NULL,
  PRIMARY KEY (id_categoria),
  UNIQUE KEY uq_categoria_nombre (nombre)
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

-- Proveedores y preventistas.
CREATE TABLE proveedor (
  id_proveedor INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  telefono VARCHAR(20) NULL,
  dias_credito INT NOT NULL DEFAULT 0,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (id_proveedor)
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;

-- Vistas de valores derivados (normalización: no se almacenan subtotales ni diferencias)
CREATE VIEW v_detalle_venta AS SELECT d.*, ROUND(d.cantidad * d.precio_unitario, 2) AS subtotal FROM detalle_venta d;
CREATE VIEW v_detalle_compra AS SELECT d.*, ROUND(d.cantidad * d.costo_unitario, 2) AS subtotal FROM detalle_compra d;
-- Efectivo esperado = base + ventas y abonos en efectivo - gastos en efectivo del cierre - pagos a proveedores en efectivo del día
CREATE VIEW v_cierre_caja AS SELECT c.*, c.base + c.total_efectivo - COALESCE((SELECT SUM(g.valor) FROM gasto g WHERE g.id_cierre = c.id_cierre AND g.medio_pago = 'EFECTIVO'), 0) - COALESCE((SELECT SUM(p.valor) FROM pago_proveedor p WHERE p.fecha = c.fecha AND p.medio_pago = 'EFECTIVO'), 0) AS esperado_efectivo,
  c.contado - (c.base + c.total_efectivo - COALESCE((SELECT SUM(g.valor) FROM gasto g WHERE g.id_cierre = c.id_cierre AND g.medio_pago = 'EFECTIVO'), 0) - COALESCE((SELECT SUM(p.valor) FROM pago_proveedor p WHERE p.fecha = c.fecha AND p.medio_pago = 'EFECTIVO'), 0)) AS diferencia FROM cierre_caja c;
