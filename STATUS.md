# STATUS — BuildMyCar

Actualizar al cerrar cada tarea. Máximo ~30 líneas.

## Fase actual
Fase 1 — Base y usuarios.

## Terminado
- [x] Definición de contexto y reglas (`AGENTS.md`, `context.md`).
- [x] Documentación inicial en `documentation/`.
- [x] Decisión: descartar una modificación es un estado (DISCARDED); lo ya pagado sigue en el total gastado.
- [x] Regla de presupuesto: "restante" se divide en margen del presupuesto y falta por comprar.
- [x] Base de `buildmycar-api`: Spring Boot, Maven Wrapper, MySQL, Flyway y Docker Compose. Arranque en `buildmycar-api/README.md`.
- [x] Tabla `users`, registro, login y cierre de sesión con JWT. Rutas en `buildmycar-api/README.md`.

## En curso
- Nada.

## Siguiente
1. Fase 2 — Garaje, cuando el propietario apruebe pasar de fase.

## Decisiones pendientes del propietario
- Eslogan, paleta de colores y logotipo.
- Tecnología de la web (decidir antes de esa fase).

## Problemas conocidos
- El login no limita los intentos fallidos: resolver antes de publicar la API.
