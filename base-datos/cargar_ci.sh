#!/usr/bin/env bash
# Crea la base de datos de pruebas en GitHub Actions. Uso: bash cargar_ci.sh "mysql -h 127.0.0.1 -uroot -p..."
# En el contenedor las conexiones no llegan como localhost, por eso los usuarios se crean con '%'.
set -euo pipefail
M="$1"
DIR="$(cd "$(dirname "$0")" && pwd)"
$M -e "DROP DATABASE IF EXISTS makuchi; DROP USER IF EXISTS 'makuchi_app'@'%', 'makuchi_backup'@'%', 'makuchi_modulos'@'%';"
$M < "$DIR/01_estructura.sql"
$M < "$DIR/03_datos_prueba.sql"
sed -e "s/'localhost'/'%'/g" -e "s/\('makuchi_app'@'%' IDENTIFIED BY '\)CAMBIAR_CONTRASENA_SEGURA/\1$BD_APP/" \
    -e "s/CAMBIAR_CONTRASENA_SEGURA/sin-uso-en-ci-2025/" "$DIR/02_usuarios_privilegios.sql" | $M
sed -e "s/'localhost'/'%'/g" -e "s/CAMBIAR_CONTRASENA_SEGURA/$BD_MODULOS/" "$DIR/06_usuario_modulos.sql" | $M
echo "Base de datos makuchi cargada."
