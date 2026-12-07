# Servicios web de la API de MAKUCHI

URL base en desarrollo: `http://localhost:8080/api`

Todas las peticiones, menos el inicio de sesión, llevan la cabecera `Authorization: Bearer <token>`. El token dura 30 minutos.
Cuerpo de los errores: `{"estado": 409, "mensaje": "texto en español", "errores": {"campo": "mensaje"}}`.

Rol: **T** = todos los usuarios autenticados · **A** = solo administrador.

## Autenticación

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| POST | `/auth/login` | Público | Inicia sesión con `{usuario, contrasena}`. Devuelve `{mensaje: "Autenticación satisfactoria.", token, idUsuario, nombre, rol}` | 200, 400, 401 «Error en la autenticación» |
| POST | `/auth/registro` | A | Registra un usuario `{nombre, usuario, contrasena, rol}`; la contraseña se guarda cifrada con BCrypt | 201, 400, 403, 409 |

## Productos

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| GET | `/productos?q=` | T | Productos activos; `q` filtra por nombre o código de barras. No incluye el costo | 200, 401 |
| GET | `/categorias` | T | Categorías ordenadas por nombre | 200 |

## Clientes

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| GET | `/clientes?q=` | T | Clientes activos; `q` filtra por nombre o apodo | 200 |
| GET | `/clientes/{id}` | T | Cliente con cupo, saldo y disponible | 200, 404 |
| POST | `/clientes` | A | Registra `{nombre, apodo, telefono, direccion, cupo}` | 201, 400, 403, 409 |
| PUT | `/clientes/{id}` | A | Actualiza datos y cupo (el cupo no puede quedar menor que el saldo) | 200, 400, 404, 409 |
| DELETE | `/clientes/{id}` | A | Desactiva el cliente (solo si no tiene saldo) | 204, 404, 409 |
| GET | `/clientes/{id}/estado-cuenta` | T | Movimientos (fiados y abonos) con saldo acumulado y fiados pendientes | 200, 404 |

## Ventas

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| POST | `/ventas` | T | Registra `{items: [{idProducto, cantidad}], pagos: [{medioPago, valor, valorRecibido, numeroComprobante}]}`. Descuenta existencias y calcula el vuelto | 201, 400, 404, 409 |
| GET | `/ventas/hoy` | T | Ventas del día | 200 |
| GET | `/ventas/{id}` | T | Venta con detalle y pagos | 200, 404 |

Reglas: la suma de los pagos es igual al total; el efectivo recibido no es menor que el valor en efectivo; Nequi y Daviplata requieren comprobante; la cantidad no supera la existencia.

## Fiados y abonos

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| POST | `/fiados` | T | Registra `{idCliente, valor}` o `{idCliente, items}`. Si supera el cupo queda `PENDIENTE` | 201, 400, 404, 409 |
| GET | `/fiados?estado=PENDIENTE` | A | Fiados en el estado indicado | 200, 403 |
| PATCH | `/fiados/{id}/autorizacion` | A | Aprueba o rechaza `{aprobar: true/false}` un fiado pendiente | 200, 403, 404, 409 |
| POST | `/abonos` | T | Registra `{idCliente, valor, medioPago, numeroComprobante}` y descuenta el saldo | 201, 400, 404, 409 |

## Panel

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| GET | `/panel` | A | Ventas del día por medio de pago, cartera, productos en existencia mínima y fiados pendientes | 200, 403 |

## Códigos HTTP usados

| Código | Significado en MAKUCHI |
|---|---|
| 200 / 201 / 204 | Consulta correcta / registro creado / desactivación hecha |
| 400 | Datos con formato inválido; `errores` indica cada campo |
| 401 | Sin token, token vencido o usuario y contraseña incorrectos |
| 403 | El rol no tiene permiso para la operación |
| 404 | El registro no existe |
| 409 | Se incumple una regla del negocio (existencias, cupo, pagos, saldo, datos repetidos) |
