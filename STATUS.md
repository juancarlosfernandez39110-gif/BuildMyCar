# STATUS — BuildMyCar

Actualizar al cerrar cada tarea. Máximo ~30 líneas.

## Fase actual
Fase 4 — Presupuestos (servidor y app Android terminados).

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

## En curso
- Nada.

## Siguiente
1. Fase 5 — Catálogo de piezas, cuando el propietario apruebe pasar de fase.

## Decisiones pendientes del propietario
- Eslogan, paleta de colores y logotipo.
- Tecnología de la web (decidir antes de esa fase).

## Problemas conocidos
- La app no se ha probado todavía en un emulador ni en un móvil, solo con pruebas automáticas.
- La app usa los colores por defecto de Material y no tiene icono propio hasta definir paleta y logotipo.
- El login no limita los intentos fallidos: resolver antes de publicar la API.
