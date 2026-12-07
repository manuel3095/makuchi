-- 06_usuario_modulos.sql – Usuario para los módulos de práctica JDBC y Servlets (Guía 7).
-- Solo puede trabajar sobre la tabla cliente, incluido DELETE para el CRUD completo.
-- Antes de ejecutar, reemplace CAMBIAR_CONTRASENA_SEGURA y no guarde la contraseña real en el repositorio.
CREATE USER IF NOT EXISTS 'makuchi_modulos'@'localhost' IDENTIFIED BY 'CAMBIAR_CONTRASENA_SEGURA';
GRANT SELECT, INSERT, UPDATE, DELETE ON makuchi.cliente TO 'makuchi_modulos'@'localhost';
FLUSH PRIVILEGES;
