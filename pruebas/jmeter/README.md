# Prueba de carga de la API de MAKUCHI con Apache JMeter

`makuchi-carga.jmx` simula el uso simultáneo de la API con tres grupos de usuarios:

| Grupo | Usuarios | Ciclos | Peticiones |
|---|---|---|---|
| 1. Ingreso concurrente | 10 | 5 | `POST /api/auth/login` (administrador) |
| 2. Consultas del mostrador | 25 | 20 | productos, clientes, estado de cuenta y ventas del día (vendedor) |
| 3. Panel del administrador | 5 | 20 | `GET /api/panel` |

Cada petición debe responder con código 200 y en menos de 2 segundos (`limiteMs`).

## Ejecución

1. Instale Java 21 y descargue Apache JMeter 5.6.3 desde https://jmeter.apache.org/download_jmeter.cgi.
2. Inicie la API de MAKUCHI (por defecto en `http://localhost:8080`).
3. Para verla con interfaz gráfica, abra `bin/jmeter` y cargue `makuchi-carga.jmx`.
4. Para ejecutarla desde la terminal y generar el informe HTML:

```bash
jmeter -n -t pruebas/jmeter/makuchi-carga.jmx -l resultados.jtl -e -o reporte-jmeter \
  -JclaveAdmin="<contraseña de admin>" -JclaveVendedor="<contraseña de vendedor1>"
```

Contra el servidor en internet agregue `-Jprotocolo=https -Jhost=<dirección de la API> -Jpuerto=443`.
Las contraseñas no se guardan en el archivo de la prueba.
