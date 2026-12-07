#!/bin/bash
# Instala MAKUCHI en un servidor o máquina virtual Ubuntu con Apache, MySQL y Java 21.
# Uso (como administrador):
#   sudo MAKUCHI_DB_CLAVE=... MAKUCHI_BACKUP_CLAVE=... MAKUCHI_JWT_CLAVE=... \
#        JAR=/ruta/makuchi-api-0.4.0.jar DIST=/ruta/dist bash instalar-servidor.sh
# Variables opcionales: MYSQL_ADMIN (por defecto "mysql", que en Ubuntu entra como root del sistema),
# MAKUCHI_DEMO=true con MAKUCHI_DEMO_CLAVE_ADMIN y MAKUCHI_DEMO_CLAVE_VENDEDOR para crear usuarios de prueba.
set -euo pipefail
DIR="$(cd "$(dirname "$0")" && pwd)"
RAIZ="$(cd "$DIR/../.." && pwd)"
: "${MAKUCHI_DB_CLAVE:?Defina MAKUCHI_DB_CLAVE}"
: "${MAKUCHI_BACKUP_CLAVE:?Defina MAKUCHI_BACKUP_CLAVE}"
: "${MAKUCHI_JWT_CLAVE:?Defina MAKUCHI_JWT_CLAVE (32 o más caracteres)}"
: "${JAR:?Defina JAR con la ruta del archivo makuchi-api-*.jar}"
: "${DIST:?Defina DIST con la carpeta dist del front-end}"
MYSQL_ADMIN="${MYSQL_ADMIN:-mysql}"

echo "== 1. Paquetes: Apache, MySQL y Java 21"
export DEBIAN_FRONTEND=noninteractive
apt-get update -q
apt-get install -y -q apache2 mysql-server openjdk-21-jre-headless curl
systemctl enable --now mysql apache2

echo "== 2. Base de datos makuchi y usuarios con privilegios mínimos"
if ! $MYSQL_ADMIN -N -e "SHOW DATABASES LIKE 'makuchi'" | grep -q makuchi; then
  $MYSQL_ADMIN --default-character-set=utf8mb4 < "$RAIZ/base-datos/01_estructura.sql"
  $MYSQL_ADMIN --default-character-set=utf8mb4 < "$RAIZ/base-datos/03_datos_prueba.sql"
fi
$MYSQL_ADMIN <<SQL
CREATE USER IF NOT EXISTS 'makuchi_app'@'localhost' IDENTIFIED BY '${MAKUCHI_DB_CLAVE}';
GRANT SELECT, INSERT, UPDATE ON makuchi.* TO 'makuchi_app'@'localhost';
CREATE USER IF NOT EXISTS 'makuchi_backup'@'localhost' IDENTIFIED BY '${MAKUCHI_BACKUP_CLAVE}';
GRANT SELECT, LOCK TABLES, SHOW VIEW, EVENT, TRIGGER ON makuchi.* TO 'makuchi_backup'@'localhost';
GRANT PROCESS ON *.* TO 'makuchi_backup'@'localhost';
FLUSH PRIVILEGES;
SQL

echo "== 3. API como servicio del sistema (systemd)"
id makuchi >/dev/null 2>&1 || useradd --system --no-create-home --shell /usr/sbin/nologin makuchi
install -d -o makuchi -g makuchi /opt/makuchi
install -m 644 "$JAR" /opt/makuchi/makuchi-api.jar
install -d -m 750 /etc/makuchi
cat > /etc/makuchi/makuchi.env <<ENV
MAKUCHI_DB_URL=jdbc:mysql://localhost:3306/makuchi?serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&useSSL=false
MAKUCHI_DB_USUARIO=makuchi_app
MAKUCHI_DB_CLAVE=${MAKUCHI_DB_CLAVE}
MAKUCHI_JWT_CLAVE=${MAKUCHI_JWT_CLAVE}
MAKUCHI_CORS=http://localhost
MAKUCHI_DEMO=${MAKUCHI_DEMO:-false}
MAKUCHI_DEMO_CLAVE_ADMIN=${MAKUCHI_DEMO_CLAVE_ADMIN:-}
MAKUCHI_DEMO_CLAVE_VENDEDOR=${MAKUCHI_DEMO_CLAVE_VENDEDOR:-}
ENV
chmod 600 /etc/makuchi/makuchi.env
cat > /etc/systemd/system/makuchi-api.service <<UNIT
[Unit]
Description=API REST de MAKUCHI
After=network.target mysql.service
Requires=mysql.service

[Service]
User=makuchi
EnvironmentFile=/etc/makuchi/makuchi.env
ExecStart=/usr/bin/java -XX:MaxRAMPercentage=60 -jar /opt/makuchi/makuchi-api.jar
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
UNIT
systemctl daemon-reload
systemctl enable makuchi-api
systemctl restart makuchi-api

echo "== 4. Sitio web en Apache"
rm -rf /var/www/makuchi && mkdir -p /var/www/makuchi
cp -r "$DIST"/. /var/www/makuchi/
install -m 644 "$DIR/../apache/makuchi.conf" /etc/apache2/sites-available/makuchi.conf
grep -q "MAKUCHI_API" /etc/apache2/envvars || echo "export MAKUCHI_API=http://127.0.0.1:8080" >> /etc/apache2/envvars
a2enmod -q proxy proxy_http headers
a2dissite -q 000-default || true
a2ensite -q makuchi
apache2ctl configtest
systemctl restart apache2

echo "== 5. Verificación"
for i in $(seq 1 60); do
  [ "$(curl -s -o /dev/null -w '%{http_code}' http://localhost/api/estado)" = "200" ] && break
  sleep 2
done
echo "Sitio web:          $(curl -s -o /dev/null -w '%{http_code}' http://localhost/)"
echo "API por Apache:     $(curl -s http://localhost/api/estado)"
systemctl is-active mysql apache2 makuchi-api
echo "MAKUCHI quedó instalado. Abra http://<dirección del servidor>/ en el navegador."
