# MAKUCHI

Sistema web responsivo para la gestión de la tienda **La Gran Parada** (Riohacha, La Guajira): ventas de mostrador con pagos combinados (efectivo, Nequi y Daviplata), clientes con cupo de crédito, fiados, abonos, autorización de fiados que superan el cupo e indicadores para el administrador.

Proyecto formativo del programa Tecnólogo en Análisis y Desarrollo de Software (ADSO) del SENA, ficha 3186600.
Autor: Manuel José Passo Pacheco · Instructor: Juan Mauricio Morales Hernández.

## Estructura del repositorio

| Carpeta | Contenido | Tecnología |
|---|---|---|
| `base-datos/` | Scripts de la base de datos (estructura, usuarios, datos de prueba, consultas) | MySQL 8 |
| `modulo-jdbc/` | CRUD de clientes con JDBC (insertar, consultar, actualizar, eliminar) | Java 21, JDBC, JUnit 5 |
| `modulo-web-servlets/` | Módulo web de clientes con formularios GET y POST | Jakarta Servlets 6, JSP, Tomcat 10 |
| `makuchi-api/` | API REST del sistema con autenticación por token | Spring Boot 3.5, Spring Security, JPA |
| `makuchi-web/` | Front-end del sistema | React 19, Vite, React Router, Bootstrap 5 |
| `docs/` | Colección de Postman, lista de servicios y documentación | Postman |
| `.github/workflows/` | Integración continua: compilación y pruebas en cada cambio | GitHub Actions |

## Requisitos

- Java 21 (JDK) y Maven 3.9
- Node.js 22
- MySQL 8.0
- Apache Tomcat 10.1 (solo para `modulo-web-servlets`)

## Puesta en marcha

### 1. Base de datos

```bash
mysql -u root -p --default-character-set=utf8mb4 < base-datos/01_estructura.sql
mysql -u root -p --default-character-set=utf8mb4 < base-datos/03_datos_prueba.sql
```

Antes de ejecutar `02_usuarios_privilegios.sql` y `06_usuario_modulos.sql`, reemplace `CAMBIAR_CONTRASENA_SEGURA` por una contraseña propia en una copia local del archivo (no la suba al repositorio).

### 2. API (makuchi-api)

Los datos sensibles se leen de variables de entorno:

| Variable | Uso |
|---|---|
| `MAKUCHI_DB_URL` | URL JDBC (por defecto `jdbc:mysql://localhost:3306/makuchi`) |
| `MAKUCHI_DB_USUARIO` / `MAKUCHI_DB_CLAVE` | Usuario de base de datos (`makuchi_app`) |
| `MAKUCHI_JWT_CLAVE` | Clave para firmar los tokens (mínimo 32 caracteres) |
| `MAKUCHI_CORS` | Orígenes permitidos del front-end, separados por coma (por defecto `http://localhost:5173,http://localhost:4173`) |
| `MAKUCHI_DEMO`, `MAKUCHI_DEMO_CLAVE_ADMIN`, `MAKUCHI_DEMO_CLAVE_VENDEDOR` | Solo desarrollo: asigna contraseñas a los usuarios de prueba `admin` y `vendedor1` |

```bash
cd makuchi-api
mvn spring-boot:run
```

La API queda en `http://localhost:8080/api`. La lista de servicios está en [docs/ENDPOINTS.md](docs/ENDPOINTS.md).

### 3. Front-end (makuchi-web)

```bash
cd makuchi-web
npm install
npm run dev
```

Abra `http://localhost:5173`. En desarrollo, Vite redirige `/api` a la API en el puerto 8080.

### 4. Módulos de práctica

```bash
# CRUD JDBC
cd modulo-jdbc && mvn compile exec:java

# Servlets y JSP: genera target/makuchi-clientes.war para copiar en la carpeta webapps de Tomcat 10
cd modulo-web-servlets && mvn package
```

## Pruebas

```bash
cd makuchi-api && mvn test            # pruebas unitarias
cd makuchi-web && npm test            # pruebas del front-end
npx newman run docs/postman/MAKUCHI_API.postman_collection.json \
  --env-var claveAdmin=... --env-var claveVendedor=...   # pruebas de la API con Postman
```

GitHub Actions ejecuta todas las pruebas, incluidas las de integración con MySQL y la colección de Postman, en cada `push` a `main`, `develop` y `feature/*`.

## Flujo de trabajo con Git

- `main`: versiones estables entregadas.
- `develop`: integración de las funcionalidades terminadas.
- `feature/<nombre>`: una rama por funcionalidad; se integra a `develop` con `merge --no-ff`.
- Mensajes de commit con el formato *Conventional Commits* (`feat:`, `fix:`, `docs:`, `test:`, `chore:`, `ci:`).

## Licencia

Proyecto académico. Uso educativo.
