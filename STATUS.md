# STATUS — BuildMyCar

Actualizar al cerrar cada tarea. Máximo ~30 líneas.

## Fase actual
Fase 9 — Parte social (terminada, pendiente de la revisión del propietario).

## Terminado
- [x] Fases 1 y 2: base del servidor, registro, login y cierre de sesión, y garaje.
- [x] Fases 3 y 4: proyectos, modificaciones y presupuestos, y app Android en `BuildMyCar/`.
- [x] Fases 5 y 6: catálogo y piezas personales; fotos, antes y después, cronología y diseño negro y ámbar (#FFB300).
- [x] Fase 7: web en `buildmycar-web/` (React con TypeScript), con lo mismo que la app Android.
- [x] Fase 9: perfil público opcional, compartir proyectos, «Explorar» y denuncias, en servidor, app y web.
- [x] Skills para los agentes en `.claude/skills/`: cerrar fase, nueva pantalla y actualizar catálogo.

## En curso
- Nada.

## Siguiente
1. Fase 8 — IA, cuando el propietario apruebe pasar de fase y se defina su alcance.

## Decisiones pendientes del propietario
- Eslogan y logotipo.
- Si se publica la web en internet, y dónde.

## Problemas conocidos
- 65 de las 85 piezas del catálogo tienen un precio estimado, sin comprobar en una tienda.
- La app no se ha probado todavía en un emulador ni en un móvil, solo con pruebas automáticas.
- La app y la web no tienen icono propio hasta definir el logotipo.
- El registro no comprueba que el correo sea de quien lo usa: resolver antes de publicar la API.
- Las fotos se guardan en MySQL y no hay límite por usuario: revisar antes de publicar la API.
- El login no limita los intentos fallidos: resolver antes de publicar la API.
