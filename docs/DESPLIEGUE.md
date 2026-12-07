# Despliegue de MAKUCHI

| Componente | Servicio | Plan |
|---|---|---|
| Base de datos MySQL | TiDB Cloud Starter (compatible con MySQL) | Gratuito |
| API Spring Boot (`makuchi-api`) | Render, servicio web con Docker | Gratuito (se suspende tras 15 minutos sin uso y tarda cerca de un minuto en despertar) |
| Front-end React (`makuchi-web`) | Render, sitio estático | Gratuito |
| App Android (`makuchi-movil`) | APK que se instala en el celular y consume la API | — |

## 1. Base de datos en TiDB Cloud

1. Cree la cuenta en https://tidbcloud.com (puede entrar con GitHub).
2. Cree una instancia **Starter** llamada `makuchi`.
3. Abra el **SQL Editor**, pegue el contenido de `base-datos/nube/makuchi_tidb.sql` y ejecútelo.
   Este archivo se genera con `python3 base-datos/nube/generar_tidb.py` a partir de los scripts MySQL.
4. En **Connect** elija Java (JDBC), genere la contraseña y anote el host, el usuario y la contraseña.
5. La URL JDBC queda así (TiDB exige conexión cifrada):
   `jdbc:mysql://HOST:4000/makuchi?sslMode=VERIFY_IDENTITY&serverTimezone=America/Bogota&useUnicode=true&characterEncoding=UTF-8`

## 2. API y front-end en Render

1. Cree la cuenta en https://render.com con GitHub y autorice el repositorio `manuel3095/makuchi`.
2. Elija **New > Blueprint** y seleccione el repositorio: Render lee `render.yaml` y crea `makuchi-api` y `makuchi-web`.
3. Escriba los valores que pide (no se guardan en el repositorio):

| Variable | Valor |
|---|---|
| `MAKUCHI_DB_URL` | URL JDBC del paso 1 |
| `MAKUCHI_DB_USUARIO` / `MAKUCHI_DB_CLAVE` | Usuario y contraseña de TiDB |
| `MAKUCHI_DEMO_CLAVE_ADMIN` / `MAKUCHI_DEMO_CLAVE_VENDEDOR` | Contraseñas para los usuarios `admin` y `vendedor1` |

`MAKUCHI_JWT_CLAVE` la genera Render; `VITE_API_URL` y `MAKUCHI_CORS` se enlazan solas entre los dos servicios.

4. Pulse **Apply**. Cada `push` a `main` vuelve a desplegar.
5. Verifique la API en `https://<makuchi-api>.onrender.com/api/estado` (responde `{"estado":"ok"}`).

## 3. App Android

En la pantalla de ingreso toque **Cambiar servidor** y escriba la URL de la API en Render. También se puede compilar con la URL por defecto:
`./gradlew assembleDebug -PmakuchiApiUrl=https://<makuchi-api>.onrender.com`
