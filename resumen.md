## Resultados de las pruebas de MAKUCHI
### Módulo JDBC
```
1. INSERTAR
   Cliente insertado con id 5
2. CONSULTAR
   Por id: 5    Carmen Ríos            La del 20    3025550002  cupo       80.000  saldo            0
   Lista de clientes activos:
   5    Carmen Ríos            La del 20    3025550002  cupo       80.000  saldo            0
   2    Luis Gómez                          3015550001  cupo      100.000  saldo            0
   1    Rosa Pérez             La del 12    3005550000  cupo      150.000  saldo        8.500
3. ACTUALIZAR (cupo 80.000 -> 120.000)
   5    Carmen Ríos            La del 20    3025550002  cupo      120.000  saldo            0
   Validación: celular inválido
   Rechazado: Escriba un celular de 10 dígitos que empiece por 3.
4. ELIMINAR
   Cliente 5 eliminado: true
   Consulta después de eliminar: no existe
   Cliente 1: El cliente tiene fiados o abonos registrados; no se puede eliminar, solo desactivar.
```
### API Spring Boot (JUnit)
```
-------------------------------------------------------------------------------
Test set: co.makuchi.api.integracion.ApiIntegracionTest
-------------------------------------------------------------------------------
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 8.173 s -- in co.makuchi.api.integracion.ApiIntegracionTest
-------------------------------------------------------------------------------
Test set: co.makuchi.api.service.AbonoServiceTest
-------------------------------------------------------------------------------
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.113 s -- in co.makuchi.api.service.AbonoServiceTest
-------------------------------------------------------------------------------
Test set: co.makuchi.api.service.FiadoServiceTest
-------------------------------------------------------------------------------
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.621 s -- in co.makuchi.api.service.FiadoServiceTest
-------------------------------------------------------------------------------
Test set: co.makuchi.api.service.ReglasPagoTest
-------------------------------------------------------------------------------
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.017 s -- in co.makuchi.api.service.ReglasPagoTest
```
### Colección de Postman (Newman)
```
(node:3694) [DEP0176] DeprecationWarning: fs.F_OK is deprecated, use fs.constants.F_OK instead
(Use `node --trace-deprecation ...` to show where the warning was created)
newman

MAKUCHI API

❏ 1. Autenticación
↳ Login administrador correcto
  POST http://localhost:8080/api/auth/login [200 OK, 779B, 86ms]
  ✓  Código 200
  ✓  Mensaje de autenticación satisfactoria
  ✓  Entrega token y rol

↳ Login vendedor correcto
  POST http://localhost:8080/api/auth/login [200 OK, 770B, 69ms]
  ✓  Código 200
  ✓  Rol vendedor

↳ Login con contraseña incorrecta
  POST http://localhost:8080/api/auth/login [401 Unauthorized, 535B, 68ms]
  ✓  Código 401
  ✓  Mensaje de error en la autenticación

↳ Login con usuario inexistente
  POST http://localhost:8080/api/auth/login [401 Unauthorized, 535B, 7ms]
  ✓  Código 401

↳ Login con campos vacíos
  POST http://localhost:8080/api/auth/login [400 Bad Request, 539B, 4ms]
  ✓  Código 400
  ✓  Errores por campo

↳ Registrar usuario (administrador)
  POST http://localhost:8080/api/auth/registro [201 Created, 529B, 70ms]
  ✓  Código 201
  ✓  No devuelve la contraseña
  ✓  Usuario creado activo

↳ Login del usuario registrado
  POST http://localhost:8080/api/auth/login [200 OK, 786B, 66ms]
  ✓  Código 200

↳ Registrar usuario repetido
  POST http://localhost:8080/api/auth/registro [409 Conflict, 521B, 6ms]
  ✓  Código 409

↳ Registrar usuario con datos cortos
  POST http://localhost:8080/api/auth/registro [400 Bad Request, 593B, 3ms]
  ✓  Código 400
  ✓  Rechaza usuario de menos de 4 y contraseña de menos de 8 caracteres

↳ Registrar usuario siendo vendedor
  POST http://localhost:8080/api/auth/registro [403 Forbidden, 527B, 6ms]
  ✓  Código 403

❏ 2. Productos
↳ Sin token
  GET http://localhost:8080/api/productos [401 Unauthorized, 509B, 1ms]
  ✓  Código 401

↳ Listar productos
  GET http://localhost:8080/api/productos [200 OK, 1.49kB, 32ms]
  ✓  Código 200
  ✓  Lista con productos
  ✓  No muestra el costo

↳ Buscar por nombre
  GET http://localhost:8080/api/productos?q=arroz [200 OK, 639B, 10ms]
  ✓  Código 200
  ✓  Encuentra el arroz

↳ Listar categorías
  GET http://localhost:8080/api/categorias [200 OK, 571B, 6ms]
  ✓  Código 200

❏ 3. Clientes
↳ Registrar cliente
  POST http://localhost:8080/api/clientes [201 Created, 589B, 23ms]
  ✓  Código 201
  ✓  Saldo inicial cero

↳ Registrar cliente con datos inválidos
  POST http://localhost:8080/api/clientes [400 Bad Request, 631B, 4ms]
  ✓  Código 400
  ✓  Indica los tres campos

↳ Registrar cliente con celular repetido
  POST http://localhost:8080/api/clientes [409 Conflict, 516B, 6ms]
  ✓  Código 409

↳ Registrar cliente siendo vendedor
  POST http://localhost:8080/api/clientes [403 Forbidden, 527B, 3ms]
  ✓  Código 403

↳ Consultar cliente
  GET http://localhost:8080/api/clientes/3 [200 OK, 593B, 9ms]
  ✓  Código 200
  ✓  Disponible = cupo − saldo

↳ Buscar clientes
  GET http://localhost:8080/api/clientes?q=postman [200 OK, 595B, 7ms]
  ✓  Código 200
  ✓  Encuentra el cliente

↳ Actualizar cupo
  PUT http://localhost:8080/api/clientes/3 [200 OK, 590B, 8ms]
  ✓  Código 200
  ✓  Cupo actualizado

↳ Consultar cliente inexistente
  GET http://localhost:8080/api/clientes/999999 [404 Not Found, 515B, 5ms]
  ✓  Código 404

❏ 4. Ventas
↳ Venta con efectivo y Nequi
  POST http://localhost:8080/api/ventas [201 Created, 953B, 57ms]
  ✓  Código 201
  ✓  Total 11.500
  ✓  Vuelto 3.500

↳ Pagos que no suman el total
  POST http://localhost:8080/api/ventas [409 Conflict, 544B, 7ms]
  ✓  Código 409

↳ Nequi sin comprobante
  POST http://localhost:8080/api/ventas [409 Conflict, 512B, 7ms]
  ✓  Código 409

↳ Cantidad mayor que la existencia
  POST http://localhost:8080/api/ventas [409 Conflict, 537B, 5ms]
  ✓  Código 409
  ✓  Mensaje de existencia

↳ Cantidad decimal de un producto por unidad
  POST http://localhost:8080/api/ventas [409 Conflict, 521B, 5ms]
  ✓  Código 409
  ✓  Exige unidades enteras

↳ Venta sin productos
  POST http://localhost:8080/api/ventas [400 Bad Request, 544B, 3ms]
  ✓  Código 400

↳ Consultar venta
  GET http://localhost:8080/api/ventas/3 [200 OK, 971B, 12ms]
  ✓  Código 200

↳ Ventas del día
  GET http://localhost:8080/api/ventas/hoy [200 OK, 973B, 10ms]
  ✓  Código 200
  ✓  Incluye la venta registrada

❏ 5. Fiados y abonos
↳ Fiado dentro del cupo
  POST http://localhost:8080/api/fiados [201 Created, 619B, 15ms]
  ✓  Código 201
  ✓  Queda vigente

↳ Fiado con productos
  POST http://localhost:8080/api/fiados [201 Created, 615B, 12ms]
  ✓  Código 201
  ✓  Valor según el precio
  ✓  Tiene venta asociada

↳ Fiado que supera el cupo
  POST http://localhost:8080/api/fiados [201 Created, 621B, 5ms]
  ✓  Código 201
  ✓  Queda pendiente

↳ Fiados pendientes (vendedor)
  GET http://localhost:8080/api/fiados?estado=PENDIENTE [403 Forbidden, 527B, 3ms]
  ✓  Código 403

↳ Fiados pendientes (administrador)
  GET http://localhost:8080/api/fiados?estado=PENDIENTE [200 OK, 812B, 9ms]
  ✓  Código 200
  ✓  Incluye el fiado pendiente

↳ Aprobar fiado sobre el cupo
  PATCH http://localhost:8080/api/fiados/5/autorizacion [200 OK, 617B, 10ms]
  ✓  Código 200
  ✓  Queda vigente

↳ Resolver dos veces
  PATCH http://localhost:8080/api/fiados/5/autorizacion [409 Conflict, 496B, 5ms]
  ✓  Código 409

↳ Abono mayor que el saldo
  POST http://localhost:8080/api/abonos [409 Conflict, 522B, 10ms]
  ✓  Código 409

↳ Abono Daviplata sin comprobante
  POST http://localhost:8080/api/abonos [409 Conflict, 525B, 5ms]
  ✓  Código 409

↳ Abono en efectivo
  POST http://localhost:8080/api/abonos [201 Created, 571B, 8ms]
  ✓  Código 201
  ✓  Saldo resultante 63.200

↳ Estado de cuenta
  GET http://localhost:8080/api/clientes/3/estado-cuenta [200 OK, 976B, 16ms]
  ✓  Código 200
  ✓  Cuatro movimientos
  ✓  Último saldo igual al saldo del cliente

↳ Desactivar cliente con saldo
  DELETE http://localhost:8080/api/clientes/3 [409 Conflict, 523B, 5ms]
  ✓  Código 409

❏ 6. Panel
↳ Panel (vendedor)
  GET http://localhost:8080/api/panel [403 Forbidden, 527B, 3ms]
  ✓  Código 403

↳ Panel (administrador)
  GET http://localhost:8080/api/panel [200 OK, 554B, 20ms]
  ✓  Código 200
  ✓  Tiene los indicadores

┌─────────────────────────┬──────────────────┬──────────────────┐
│                         │         executed │           failed │
├─────────────────────────┼──────────────────┼──────────────────┤
│              iterations │                1 │                0 │
├─────────────────────────┼──────────────────┼──────────────────┤
│                requests │               44 │                0 │
├─────────────────────────┼──────────────────┼──────────────────┤
│            test-scripts │               44 │                0 │
├─────────────────────────┼──────────────────┼──────────────────┤
│      prerequest-scripts │                2 │                0 │
├─────────────────────────┼──────────────────┼──────────────────┤
│              assertions │               75 │                0 │
├─────────────────────────┴──────────────────┴──────────────────┤
│ total run duration: 1199ms                                    │
├───────────────────────────────────────────────────────────────┤
│ total data received: 9.24kB (approx)                          │
├───────────────────────────────────────────────────────────────┤
│ average response time: 16ms [min: 1ms, max: 86ms, s.d.: 21ms] │
└───────────────────────────────────────────────────────────────┘
```
### Recorrido del front-end (Playwright)
```
CUMPLE | HU-01 | Con contraseña incorrecta muestra el mensaje de error en la autenticación
CUMPLE | HU-01 y HU-21 | El administrador entra al panel principal
CUMPLE | HU-03 | Muestra errores de validación en nombre, celular y cupo
CUMPLE | HU-03 | El cliente registrado aparece en la lista
CUMPLE | HU-04 | El fiado que supera el cupo queda pendiente
CUMPLE | HU-07 | El fiado autorizado sale de la lista de pendientes
CUMPLE | HU-05 | Rechaza un abono mayor que el saldo
CUMPLE | HU-05 y HU-06 | El abono aparece en el estado de cuenta
CUMPLE | HU-01 | El vendedor entra directamente a Ventas
CUMPLE | HU-09 | Calcula total $ 11.500 y vuelto $ 3.500
CUMPLE | HU-09 | La venta queda registrada con su número
CUMPLE | HU-10 | La venta aparece en las ventas del día
CUMPLE | HU-13 | La leche aparece «En el mínimo» después de la venta
CUMPLE | HU-02 | El vendedor no puede abrir el panel del administrador

Verificaciones: 14 · Fallidas: 0
```
### Prueba de carga (JMeter)
```
Muestra | Peticiones | Errores | Promedio ms | Mediana ms | P90 ms | Máximo ms
Iniciar sesión (admin) | 55 | 0 | 96 | 98 | 114 | 142
Iniciar sesión (vendedor1) | 25 | 0 | 88 | 68 | 122 | 191
Buscar productos | 500 | 0 | 7 | 3 | 16 | 30
Listar clientes | 500 | 0 | 5 | 2 | 12 | 33
Panel del día | 100 | 0 | 26 | 26 | 36 | 50
Estado de cuenta del cliente 1 | 500 | 0 | 9 | 5 | 20 | 37
Ventas del día | 500 | 0 | 14 | 7 | 32 | 51
TOTAL | 2180 | 0 | 13 | 5 | 28 | 191
```
