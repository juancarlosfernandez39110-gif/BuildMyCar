# STATUS — BuildMyCar

Actualizar al cerrar cada tarea. Máximo ~30 líneas.

## Fase actual
Fase 8 — IA (terminada, pendiente de la revisión del propietario). La fase 9 se hace en paralelo.

## Terminado
- [x] Fases 1 a 4: base del servidor, cuentas, garaje, proyectos, modificaciones y presupuestos, y app Android en `BuildMyCar/`.
- [x] Fases 5 a 7: catálogo y piezas personales; fotos, cronología y diseño negro y ámbar (#FFB300); web en `buildmycar-web/` con lo mismo que la app.
- [x] Fase 8: ideas de piezas y resumen de proyecto con IA, en servidor, app y web. Apagadas sin clave.
- [x] Suscripción a la IA: planes Básico (4,99 €) y Premium (9,99 €) con Google Play. Falta conectarla con una cuenta de Google Play Console.
- [x] Skills para los agentes en `.claude/skills/`: cerrar fase, nueva pantalla y actualizar catálogo.

## Siguiente
1. Fase 9 — Parte social, aprobada y en marcha.

## Decisiones pendientes del propietario
- Eslogan y logotipo.
- Si se publica la web en internet, y dónde.
- Cuándo activar la IA: necesita una clave de Anthropic y cuesta dinero.
- Cuándo crear la cuenta de Google Play Console (25 $, una vez) para poder cobrar.

## Problemas conocidos
- La IA no se ha probado con respuestas reales, solo simuladas: revisar su calidad y su coste al activarla.
- La suscripción no se ha probado con Google Play real, solo simulado: hacer compras de prueba antes de publicar.
- 65 de las 85 piezas del catálogo tienen un precio estimado, sin comprobar en una tienda.
- La app no se ha probado todavía en un emulador ni en un móvil, solo con pruebas automáticas.
- La app y la web no tienen icono propio hasta definir el logotipo.
- Las fotos se guardan en MySQL y no hay límite por usuario: revisar antes de publicar la API.
- El login no limita los intentos fallidos: resolver antes de publicar la API.
