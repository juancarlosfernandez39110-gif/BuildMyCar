# STATUS — BuildMyCar

Actualizar al cerrar cada tarea. Máximo ~30 líneas.

## Fase actual
Fase 9 — Parte social (terminada, pendiente de la revisión del propietario).

## Terminado
- [x] Fases 1 a 4: usuarios y sesiones, garaje, proyectos, modificaciones y presupuestos, con servidor y app Android.
- [x] Fases 5 a 7: catálogo, fotos, diseño negro y ámbar (#FFB300) y web en `buildmycar-web/`.
- [x] Fase 8: ideas de piezas y resumen de proyecto con IA, en servidor, app y web. Apagadas sin clave.
- [x] Fase 9: perfil público opcional, compartir proyectos, «Explorar» y denuncias, en servidor, app y web.
- [x] Skills para los agentes en `.claude/skills/`: cerrar fase, nueva pantalla y actualizar catálogo.

## Siguiente
1. Probar la app en un emulador o en un móvil.

## Decisiones pendientes del propietario
- Eslogan y logotipo.
- Si se publica la web en internet, y dónde.
- Cuándo activar la IA: necesita una clave de Anthropic y cuesta dinero.

## Problemas conocidos
- La IA no se ha probado con respuestas reales, solo simuladas: revisar su calidad y su coste al activarla.
- 65 de las 85 piezas del catálogo tienen un precio estimado, sin comprobar en una tienda.
- La app no se ha probado todavía en un emulador ni en un móvil, solo con pruebas automáticas.
- La app y la web no tienen icono propio hasta definir el logotipo.
- El registro no comprueba que el correo sea de quien lo usa: resolver antes de publicar la API.
- Las fotos se guardan en MySQL y no hay límite por usuario: revisar antes de publicar la API.
- El login no limita los intentos fallidos: resolver antes de publicar la API.
