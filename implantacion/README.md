# Implantación de MAKUCHI

| Carpeta | Uso |
|---|---|
| `apache/makuchi.conf` | Sitio de Apache: publica el front-end y reenvía `/api` a la API |
| `ubuntu/instalar-servidor.sh` | Instala MAKUCHI en un servidor o máquina virtual Ubuntu (Apache, MySQL, Java 21 y la API como servicio) |
| `contenedores/` | MAKUCHI con Docker Compose: MySQL, API y Apache sobre Ubuntu |
| `../base-datos/respaldo/` | Respaldo con `mysqldump` y restauración verificada |

Cada cambio en el repositorio ejecuta estos scripts en GitHub Actions (trabajo «Implantación») y publica
los resultados y las capturas en la rama `reportes-implantacion`.
