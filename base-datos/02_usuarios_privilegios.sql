-- 02_usuarios_privilegios.sql – Usuarios de base de datos con privilegios mínimos (política de confidencialidad)
-- Antes de ejecutar, reemplace CAMBIAR_CONTRASENA_SEGURA por contraseñas reales y no las guarde en el repositorio.
CREATE USER 'makuchi_app'@'localhost' IDENTIFIED BY 'CAMBIAR_CONTRASENA_SEGURA';
GRANT SELECT, INSERT, UPDATE ON makuchi.* TO 'makuchi_app'@'localhost';
CREATE USER 'makuchi_backup'@'localhost' IDENTIFIED BY 'CAMBIAR_CONTRASENA_SEGURA';
GRANT SELECT, LOCK TABLES, SHOW VIEW, EVENT, TRIGGER ON makuchi.* TO 'makuchi_backup'@'localhost';
