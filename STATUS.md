# STATUS — BuildMyCar

Actualizar al cerrar cada tarea. Máximo ~30 líneas.

## Fase actual
Fase 6 — Fotos y progreso (servidor y app Android terminados).

## Terminado
- [x] Definición de contexto y reglas (`AGENTS.md`, `context.md`).
- [x] Documentación inicial en `documentation/`.
- [x] Decisión: descartar una modificación es un estado (DISCARDED); lo ya pagado sigue en el total gastado.
- [x] Regla de presupuesto: "restante" se divide en margen del presupuesto y falta por comprar.
- [x] Base de `buildmycar-api`: Spring Boot, Maven Wrapper, MySQL, Flyway y Docker Compose. Arranque en `buildmycar-api/README.md`.
- [x] Tabla `users`, registro, login y cierre de sesión con JWT. Rutas en `buildmycar-api/README.md`.
- [x] Garaje: tabla `cars` y rutas para añadir, ver, editar y borrar coches propios. Rutas en `buildmycar-api/README.md`.
- [x] Proyectos y modificaciones: tablas `projects` y `modifications`, y sus rutas en `buildmycar-api/README.md`.
- [x] Decisión: al borrar un coche se borran sus proyectos y modificaciones.
- [x] App Android en `BuildMyCar/`: cuenta, garaje, ficha del coche, proyectos y modificaciones.
- [x] Presupuestos por proyecto, por coche y por categoría: rutas en `buildmycar-api/README.md` y pantallas en la app.
- [x] Catálogo de piezas: tabla `parts`, carga desde CSV, buscador, piezas personales y añadir a un proyecto. Formato en `documentation/catalog.md`.
- [x] Fotos por coche y proyecto: tablas `photos` y `photo_files`, antes y después, y cronología. Rutas en `buildmycar-api/README.md`.
- [x] Decisión: fondo negro con ámbar (#FFB300) como color de marca. Colores en `BuildMyCar/app/src/main/res/values/colors.xml`.
- [x] Skills para los agentes en `.claude/skills/`: cerrar fase, nueva pantalla y actualizar catálogo.

## En curso
- Nada.

## Siguiente
1. Fase 7 — Aplicación web, cuando el propietario apruebe pasar de fase.

## Decisiones pendientes del propietario
- Eslogan y logotipo.
- Tecnología de la web (decidir antes de esa fase).

## Problemas conocidos
- 65 de las 85 piezas del catálogo tienen un precio estimado, sin comprobar en una tienda.
- La app no se ha probado todavía en un emulador ni en un móvil, solo con pruebas automáticas.
- La app no tiene icono propio hasta definir el logotipo.
- Las fotos se guardan en MySQL y no hay límite por usuario: revisar antes de publicar la API.
- El login no limita los intentos fallidos: resolver antes de publicar la API.
