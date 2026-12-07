# Aseguramiento de la calidad de MAKUCHI

## Definición de terminado
Una historia de usuario está terminada cuando:
1. Cumple sus criterios de aceptación y el propietario la revisó.
2. Tiene pruebas automáticas en el nivel que corresponde (unitarias, integración, extremo a extremo).
3. La integración continua pasa completa, incluidos los umbrales de calidad.
4. La documentación quedó actualizada.

## Umbrales de calidad (se verifican en cada cambio)
| Medida | Herramienta | Umbral |
|---|---|---|
| Cobertura de líneas de la API | JaCoCo | 65 % o más (la compilación falla por debajo) |
| Cobertura de líneas del front-end | Vitest (v8) | 60 % o más |
| Pruebas de la API | Postman / Newman | 100 % de aserciones correctas |
| Recorrido de extremo a extremo | Playwright | Todas las verificaciones cumplen |
| Accesibilidad (WCAG 2.1 AA) | axe-core | 0 violaciones |
| Lighthouse (escritorio) | Lighthouse | 90 o más en rendimiento, accesibilidad y buenas prácticas |
| Rendimiento | JMeter | 0 % de errores y percentil 90 menor que 2 s |
| Vulnerabilidades de dependencias | npm audit | 0 altas o críticas |

## Flujo de trabajo
1. Crear una rama `feature/...` o `fix/...` desde `develop`.
2. Programar el cambio con sus pruebas.
3. Abrir una solicitud de integración con la lista de verificación de `.github/pull_request_template.md`.
4. Integrar en `develop` cuando la integración continua pasa; publicar en `main`.
5. Registrar en la bitácora (`docs/BITACORA.md`) los avances, obstáculos y decisiones.

## Exclusiones justificadas
- **SEO de Lighthouse:** MAKUCHI es un sistema interno de la tienda; `robots.txt` impide que los buscadores lo indexen, por eso la categoría SEO no es un criterio de calidad.

## Trazabilidad
En cada sprint se revisa la matriz entre historias de usuario y casos de prueba: toda historia implementada debe tener al menos una verificación propia en el recorrido de extremo a extremo.
