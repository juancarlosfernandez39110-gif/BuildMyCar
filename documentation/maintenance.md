# Mantenimiento y avisos

Cada coche tiene avisos (lo que toca hacer), un historial (lo hecho y lo que costó) y sus últimos kilómetros. Solo los ve su dueño: no se enseñan en los builds compartidos.

## Avisos

- Tocan en una fecha, a unos kilómetros o con lo que llegue antes.
- **Pronto** (`SOON`): faltan 30 días o menos, o 1.000 km o menos. **Ya toca** (`OVERDUE`): la fecha ha pasado o se han alcanzado los kilómetros. El mismo día todavía es «Pronto».
- Los kilómetros los escribe el usuario. Sin ellos, los avisos por kilómetros no pueden saltar.
- El día cambia a la hora de España.

## Al marcar uno como hecho

- Se apunta en el historial con su fecha, coste (puede ser 0) y kilómetros. Si son más que los del coche, los actualiza; nunca los baja.
- Si se repite, el siguiente se cuenta desde el día y los kilómetros en que se hizo. Sin kilómetros, desde los previstos.
- ITV, seguro e impuesto de circulación: si se hacen en los 30 días anteriores, conservan su fecha. En la ITV lo permite la norma española; el usuario puede corregir la fecha.
- Si no se repite, el aviso se borra. El historial se queda.

## Gasto

El mantenimiento se muestra aparte y sumado a lo gastado en modificaciones («Total»). No entra en el presupuesto ni en el margen de los proyectos, porque no estaba previsto en ellos.

## Cómo avisa

- **Web:** en «Mi garaje» y en la ficha del coche, al abrirla. No envía correos ni notificaciones.
- **App:** igual, y además con notificaciones del propio móvil, sin servicios externos. Android revisa los avisos una vez al día (`MaintenanceCheckService`), aunque la app esté cerrada; la hora la decide Android. Si el servidor no responde, usa la copia guardada en el móvil.
- Cada aviso se notifica dos veces como mucho: al acercarse y al pasarse. En Android 13 o posterior hace falta dar permiso, que se pide cuando ya hay un aviso.
- Al cerrar la sesión se borran del móvil la copia y las notificaciones.
