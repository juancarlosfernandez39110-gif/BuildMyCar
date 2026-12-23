---
name: cerrar-fase
description: Pasos para cerrar una fase de BuildMyCar. Úsala cuando el trabajo de una fase del roadmap esté terminado y falte comprobarlo, actualizar STATUS.md y abrir el pull request, o cuando el propietario pida cerrar la fase.
---

# Cerrar una fase

1. **Comprueba el alcance.** Compara lo hecho con la fase en `documentation/roadmap.md`. Si falta algo, termínalo o anótalo como pendiente. Si sobra algo de una fase posterior, quítalo.

2. **Ejecuta todas las pruebas** de las partes que hayan cambiado (en Windows, `.\mvnw.cmd` y `.\gradlew.bat`):
   - Servidor, en `buildmycar-api/` y con Docker abierto: `./mvnw test`
   - App, en `BuildMyCar/`: `./gradlew testDebugUnitTest assembleDebug lintDebug`
   - Web, en `buildmycar-web/`: `npm ci`, `npm test` y `npm run build`

   Si algo falla, arréglalo antes de seguir. No desactives ni borres pruebas para que pasen. Si no puedes ejecutar alguna, explica el motivo en el pull request.

3. **Revisa los cambios.** Busca contraseñas o claves, archivos ajenos a la fase y rutas de la API que no comprueben que los datos son del usuario. Cada ruta nueva con datos de usuario necesita una prueba de que otro usuario no puede acceder.

4. **Actualiza la documentación afectada:**
   - `STATUS.md`: fase actual, terminado, siguiente paso, decisiones pendientes y problemas conocidos. Máximo 30 líneas: si no cabe, agrupa lo terminado de fases anteriores en una línea por fase. No borres decisiones pendientes ni problemas sin resolver.
   - `buildmycar-api/README.md` si cambian las rutas, y el documento de `documentation/` que corresponda si cambian las tablas o las reglas.

5. **Abre el pull request** hacia `main`, en español sencillo, con estos apartados:
   - **Implementado:** qué puede hacer ahora el usuario.
   - **Decisiones para revisar:** lo que has elegido tú sin que el propietario lo confirmara, incluidas las dependencias nuevas.
   - **Pruebas:** cuáles has ejecutado y su resultado real.
   - **Pendiente:** qué falta por probar. Si la app no se ha abierto en un emulador o un móvil, dilo.

6. **Para aquí.** No fusiones el pull request ni empieces la fase siguiente sin la aprobación del propietario. Pregúntale si la aprueba e indica qué decisiones necesita tomar antes.
