#!/bin/bash
# Respaldo completo de la base de datos makuchi con mysqldump, comprimido y con fecha en el nombre.
# Uso: MAKUCHI_BACKUP_CLAVE=... bash respaldar.sh [carpeta_destino]
# Variables opcionales: BD_HOST (localhost), BD_PUERTO (3306), BD_USUARIO (makuchi_backup), DIAS_RETENCION (30).
set -euo pipefail
DESTINO="${1:-/var/backups/makuchi}"
: "${MAKUCHI_BACKUP_CLAVE:?Defina MAKUCHI_BACKUP_CLAVE}"
mkdir -p "$DESTINO"
ARCHIVO="$DESTINO/makuchi_$(date +%Y%m%d_%H%M%S).sql.gz"
export MYSQL_PWD="$MAKUCHI_BACKUP_CLAVE"
mysqldump -h "${BD_HOST:-localhost}" -P "${BD_PUERTO:-3306}" -u "${BD_USUARIO:-makuchi_backup}" \
  --single-transaction --routines --triggers --no-tablespaces --set-gtid-purged=OFF \
  --default-character-set=utf8mb4 makuchi | gzip > "$ARCHIVO"
gzip -t "$ARCHIVO"
sha256sum "$ARCHIVO" > "$ARCHIVO.sha256"
find "$DESTINO" -name 'makuchi_*.sql.gz*' -mtime +"${DIAS_RETENCION:-30}" -delete
echo "Respaldo creado: $ARCHIVO ($(du -h "$ARCHIVO" | cut -f1))"
