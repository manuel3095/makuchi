#!/bin/bash
# Se ejecuta una sola vez, cuando el contenedor de MySQL crea su volumen de datos.
set -e
M="mysql -uroot -p${MYSQL_ROOT_PASSWORD} --default-character-set=utf8mb4"
$M < /scripts/01_estructura.sql
$M < /scripts/03_datos_prueba.sql
$M <<SQL
CREATE USER 'makuchi_app'@'%' IDENTIFIED BY '${MAKUCHI_DB_CLAVE}';
GRANT SELECT, INSERT, UPDATE ON makuchi.* TO 'makuchi_app'@'%';
FLUSH PRIVILEGES;
SQL
echo "Base de datos makuchi creada."
