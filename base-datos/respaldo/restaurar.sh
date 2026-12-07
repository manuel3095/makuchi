#!/bin/bash
# Restaura un respaldo de makuchi en la base de datos indicada (por defecto makuchi_restaurada, para no
# sobrescribir la base en uso) y compara la cantidad de filas de cada tabla con la base original.
# Uso: MYSQL_ADMIN="mysql -uroot -p" bash restaurar.sh archivo.sql.gz [base_destino]
set -euo pipefail
ARCHIVO="${1:?Indique el archivo .sql.gz}"
DESTINO="${2:-makuchi_restaurada}"
MYSQL_ADMIN="${MYSQL_ADMIN:-mysql}"
[ -f "$ARCHIVO.sha256" ] && sha256sum -c "$ARCHIVO.sha256"
$MYSQL_ADMIN -e "DROP DATABASE IF EXISTS \`$DESTINO\`; CREATE DATABASE \`$DESTINO\` CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;"
gunzip -c "$ARCHIVO" | $MYSQL_ADMIN --default-character-set=utf8mb4 "$DESTINO"
echo "Tabla | Filas en makuchi | Filas restauradas | Coincide"
DIFERENCIAS=0
for T in $($MYSQL_ADMIN -N -e "SELECT table_name FROM information_schema.tables WHERE table_schema='makuchi' AND table_type='BASE TABLE' ORDER BY table_name"); do
  A=$($MYSQL_ADMIN -N -e "SELECT COUNT(*) FROM makuchi.\`$T\`")
  B=$($MYSQL_ADMIN -N -e "SELECT COUNT(*) FROM \`$DESTINO\`.\`$T\`")
  [ "$A" = "$B" ] && OK="sí" || { OK="NO"; DIFERENCIAS=$((DIFERENCIAS+1)); }
  echo "$T | $A | $B | $OK"
done
echo "Tablas con diferencias: $DIFERENCIAS"
[ "$DIFERENCIAS" -eq 0 ]
