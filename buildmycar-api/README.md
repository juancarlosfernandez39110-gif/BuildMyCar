# buildmycar-api

API REST de BuildMyCar: Java 21, Spring Boot, Maven Wrapper, MySQL 8 y Flyway.

## Necesitas

- **JDK 21** o superior (`java -version`).
- **Docker Desktop** abierto (o Docker Engine en Linux). MySQL se ejecuta dentro de Docker; no hace falta instalarlo.

Maven no hay que instalarlo: lo descarga el wrapper (`mvnw`) la primera vez.

## Arrancar el servidor

Ejecuta los comandos desde la carpeta `buildmycar-api`.

1. Crea tu configuración local, `.env`, solo la primera vez. Necesita dos contraseñas para la base de datos y una clave, `JWT_SECRET`, sin la que la API no arranca.

   En Windows (PowerShell), este bloque crea el archivo con las tres generadas al azar. Si `.env` ya existe, no lo toca:

   ```powershell
   function clave { $b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [BitConverter]::ToString($b) -replace '-' }
   $t = Get-Content .env.example -Raw -Encoding UTF8
   $t = $t.Replace('cambia-esta-clave', (clave)).Replace('cambia-esta-otra-clave', (clave)).Replace("`nJWT_SECRET=", "`nJWT_SECRET=" + (clave))
   if (Test-Path .env) { 'Ya existe .env' } else { [IO.File]::WriteAllText("$PWD\.env", $t); 'Archivo .env creado' }
   ```

   En macOS y Linux, ejecuta `cp .env.example .env`, cambia las dos contraseñas y pega en `JWT_SECRET` lo que devuelva `openssl rand -base64 32`.

2. Arranca MySQL y espera a que esté listo:

   ```
   docker compose up -d --wait
   ```

3. Arranca la API:

   | Windows (PowerShell) | macOS / Linux |
   |---|---|
   | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |

   Está lista cuando sale `Catálogo cargado`. Después parece que se queda parada, pero está en marcha: deja esa ventana abierta.

4. Abre <http://localhost:8080/actuator/health>. Debe responder con `"status":"UP"`, que confirma que la API funciona y está conectada a MySQL.

Para parar la API, pulsa `Ctrl+C`. Para parar MySQL sin perder los datos, `docker compose down`.

## Usuarios y sesiones

| Petición | Datos | Respuesta |
|---|---|---|
| `POST /api/auth/register` | `email`, `password` (mínimo 8 caracteres) | 201 con `id`, `email`, `createdAt`; 409 si el correo ya existe |
| `POST /api/auth/login` | `email`, `password` | 200 con `accessToken`, `tokenType`, `expiresAt`; 401 si no coinciden |
| `POST /api/auth/logout` | — | 204; ese token deja de servir, las demás sesiones siguen abiertas |
| `GET /api/users/me` | — | 200 con el usuario del token |

Salvo registro, login, `/actuator/health` y los builds abiertos con un QR (`/api/public/builds`), todo exige la cabecera `Authorization: Bearer <accessToken>`; si falta o no vale, responde 401. Los errores llegan como `application/problem+json`, con el texto en `detail` y, si fallan los datos, un mensaje por campo en `errors`.

## Garaje

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/cars` | — | 200 con la lista de coches del usuario |
| `POST /api/cars` | datos del coche | 201 con el coche creado |
| `GET /api/cars/{id}` | — | 200 con la ficha del coche |
| `PUT /api/cars/{id}` | datos del coche, completos | 200 con el coche actualizado; un campo opcional que no se envía queda vacío |
| `PUT /api/cars/{id}/look` | `color` y, opcional, `body` | 200 con el coche; guarda el aspecto del coche en 3D: ver [`car-3d.md`](../documentation/car-3d.md) |
| `DELETE /api/cars/{id}` | — | 204; el borrado es definitivo e incluye sus proyectos, modificaciones, mantenimiento y fotos |
| `GET /api/car-models` | — | 200 con las marcas (`brand`) y sus `models`, cada uno con `name` y `body`, para sugerirlos al añadir un coche: ver [`car-models.md`](../documentation/car-models.md) |

Datos del coche: `brand`, `model`, `year` y `engine` son obligatorios; `licensePlate` y `notes`, opcionales. Las respuestas añaden `id`, `createdAt` y `coverPhotoId` (su foto más reciente, o `null`). Si el coche no existe o es de otro usuario, responde 404.

## Proyectos y modificaciones

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/cars/{carId}/projects` | — | 200 con los proyectos del coche |
| `POST /api/cars/{carId}/projects` | `name` | 201 con el proyecto creado |
| `GET /api/projects` | — | 200 con todos los proyectos del usuario: `id`, `name`, `carBrand` y `carModel`, para elegir uno |
| `GET /api/projects/{id}` | — | 200 con el proyecto |
| `PUT /api/projects/{id}` | `name` | 200 con el proyecto actualizado |
| `DELETE /api/projects/{id}` | — | 204; borra también sus modificaciones, y sus fotos se quedan en el coche |
| `GET /api/projects/{projectId}/modifications` | — | 200 con las modificaciones del proyecto |
| `GET /api/cars/{carId}/modifications` | — | 200 con las modificaciones de todos los proyectos del coche |
| `POST /api/projects/{projectId}/modifications` | datos de la modificación | 201 con la modificación creada |
| `GET /api/modifications/{id}` | — | 200 con la modificación |
| `PUT /api/modifications/{id}` | datos de la modificación, completos | 200 con la modificación actualizada |
| `DELETE /api/modifications/{id}` | — | 204 |

Un proyecto también trae `coverPhotoId`, como los coches.

Datos de una modificación:

- `name`, `category`, `status` y `plannedCost` son obligatorios; `quantity` vale 1 si no se envía.
- `category`: `ENGINE`, `EXHAUST`, `TRANSMISSION`, `SUSPENSION`, `BRAKES`, `WHEELS`, `EXTERIOR`, `INTERIOR`, `ELECTRONICS` u `OTHER`.
- `status`: `PLANNED`, `PURCHASED`, `INSTALLED` o `DISCARDED`.
- `plannedCost` y `actualCost` son por unidad, en EUR y con 2 decimales como máximo.
- `actualCost` es obligatorio en `PURCHASED` e `INSTALLED`, no se admite en `PLANNED` y es opcional en `DISCARDED`: si al descartar no se envía, se conserva el que hubiera.

Las respuestas añaden `plannedTotal` y `actualTotal`: el coste de todas las unidades (`actualTotal` es `null` si no hay coste real).

Como con los coches, lo que no existe o es de otro usuario responde 404.

## Presupuestos

| Petición | Respuesta |
|---|---|
| `GET /api/projects/{id}/budget` | 200 con el presupuesto del proyecto |
| `GET /api/cars/{id}/budget` | 200 con el presupuesto del coche, que suma todos sus proyectos |

La respuesta trae `total` y `categories`: una entrada, con `category` y su propio `total`, por cada categoría que tenga modificaciones. Cada `total` incluye:

- `plannedTotal`: total previsto.
- `spentTotal`: total gastado.
- `margin`: margen del presupuesto; puede ser negativo.
- `remainingToBuy`: falta por comprar.
- `usedPercent`: % usado, con un decimal; `null` si no hay nada previsto.

Se calculan en cada petición con las reglas de [`budget-rules.md`](../documentation/budget-rules.md). Si el proyecto o el coche no existe o es de otro usuario, responde 404.

## Mantenimiento

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/cars/{carId}/maintenance` | — | 200 con `mileage`, `reminders`, `records` y `spending` |
| `GET /api/cars/{carId}/mileage` | — | 200 con `km` y `updatedOn`, `null` si no se han indicado |
| `PUT /api/cars/{carId}/mileage` | `km` | 200 con los kilómetros actualizados |
| `GET /api/maintenance/reminders` | — | 200 con los avisos de todos los coches; cada uno con `brand`, `model` y `reminder` |
| `POST /api/cars/{carId}/maintenance/reminders` | datos del aviso | 201 con el aviso creado |
| `GET`, `PUT` y `DELETE /api/maintenance/reminders/{id}` | datos del aviso, completos, en `PUT` | 200 con el aviso, o 204 al borrarlo |
| `POST /api/maintenance/reminders/{id}/done` | `doneOn` y `cost`; `km`, opcional | 201 con lo apuntado en el historial; prepara el siguiente aviso o, si no se repite, lo borra |
| `POST /api/cars/{carId}/maintenance/records` | datos del gasto | 201 con el gasto apuntado |
| `GET`, `PUT` y `DELETE /api/maintenance/records/{id}` | datos del gasto, completos, en `PUT` | 200 con el gasto, o 204 al borrarlo |

- `type`: `OIL`, `SERVICE`, `ITV`, `INSURANCE`, `ROAD_TAX`, `TYRES`, `BRAKES`, `TIMING_BELT`, `BATTERY`, `REPAIR` u `OTHER`. Solo `OTHER` lleva `name`, y entonces es obligatorio.
- Datos de un aviso: `type` y al menos uno de `dueOn` y `dueKm`; `everyMonths` y `everyKm`, si se repite. Las respuestas añaden `status` (`OVERDUE`, `SOON` u `OK`), `noticeFrom` (desde qué día se avisa) y `kmLeft`.
- Datos de un gasto: `type`, `doneOn` y `cost`; `km`, opcional.
- `spending` trae `maintenance`, `modifications` y `total`. El presupuesto del coche y de los proyectos no cambia.
- Lo que no existe o es de otro usuario responde 404. Reglas en [`maintenance.md`](../documentation/maintenance.md).

## Potencia por euro

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/cars/{carId}/power-gains` | — | 200 con `total`, `bestId` y `gains`, de la más reciente a la más antigua |
| `GET /api/cars/{carId}/power-gains/parts` | — | 200 con las modificaciones del coche, para elegir a cuáles se debe una mejora |
| `POST /api/cars/{carId}/power-gains` | datos de la mejora | 201 con la mejora creada |
| `GET /api/power-gains/{id}` | — | 200 con la mejora |
| `PUT /api/power-gains/{id}` | datos de la mejora, completos | 200 con la mejora actualizada |
| `DELETE /api/power-gains/{id}` | — | 204; las modificaciones no se borran |

- Datos de una mejora: `powerBefore`, `source` (`DYNO`, `MANUFACTURER` o `ESTIMATE`) y `measuredOn` son obligatorios; `powerAfter` y `modificationIds`, opcionales. La potencia va en CV, con un decimal como máximo.
- Cada mejora trae sus piezas en `parts` y sus cuentas en `result`: `powerBefore`, `powerAfter`, `gain`, `cost`, `costPerHp` y `hpPer100Euros`. Lo que no se puede calcular es `null`. `total` tiene la misma forma, y es `null` si no hay ninguna mejora completa.
- `bestId` es la mejora con el CV más barato, o `null` si no hay al menos dos que comparar.

Se calculan en cada petición con las reglas de [`power-rules.md`](../documentation/power-rules.md). Lo que no existe o es de otro usuario responde 404.

## Catálogo de piezas

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/parts` | `search`, `category` y `own`, opcionales | 200 con `parts` y `hasMore` |
| `POST /api/parts` | datos de la pieza | 201 con la pieza personal creada |
| `GET /api/parts/{id}` | — | 200 con la pieza |
| `PUT /api/parts/{id}` | datos de la pieza, completos | 200 con la pieza actualizada; 403 si es del catálogo |
| `DELETE /api/parts/{id}` | — | 204; 403 si es del catálogo |
| `POST /api/projects/{projectId}/parts` | `partId`; `quantity` vale 1 si no se envía | 201 con la modificación creada |

- El buscador devuelve las piezas del catálogo y las personales del usuario; con `own=true`, solo las personales. Todas las palabras de `search` deben aparecer en la marca o en el nombre, sin distinguir mayúsculas ni tildes.
- Devuelve 100 piezas como máximo; `hasMore` indica que hay más.
- Datos de una pieza: `name`, `category` y `price` son obligatorios; `brand` y `url`, opcionales. Las respuestas añaden `id`, `own` (si es personal) y `priceCheckedOn` (día en que se comprobó el precio; `null` si no se ha comprobado).
- Añadir una pieza a un proyecto crea una modificación `PLANNED` con una copia de su nombre, categoría y precio. Cambiar o borrar después la pieza no altera el proyecto.

El catálogo se carga desde un archivo al arrancar: ver [`catalog.md`](../documentation/catalog.md).

## ITV y homologación

| Petición | Respuesta |
|---|---|
| `GET /api/homologation` | 200 con la guía: `checkedOn` (día en que se consultaron las fuentes), `sources` y `topics` |
| `GET /api/homologation/part?name=…` | 200 con `topic`, el apartado de esa pieza según su nombre; `null` si no la reconoce |
| `GET /api/projects/{id}/homologation` | 200 con `modifications`: `modificationId`, `name`, `category` y `topic` de cada una, sin las descartadas; 404 si el proyecto no existe o es de otro usuario |

Un apartado trae `id`, `title`, `category`, `level` (`REFORM`, `DEPENDS` o `NOT_REFORM`), `codes`, `summary`, `notes` y `papers`. Es orientativo: criterio, fuentes y formato del archivo, en [`homologation.md`](../documentation/homologation.md).

## Lista de deseos

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/wishlist` | — | 200 con las piezas guardadas, de la última a la primera |
| `PUT /api/wishlist/{partId}` | — | 204; guarda la pieza. Si ya estaba, no cambia nada |
| `DELETE /api/wishlist/{partId}` | — | 204; la quita de la lista, no del catálogo |
| `POST /api/wishlist/{partId}/move` | `projectId` | 201 con la modificación creada, como al añadir una pieza a un proyecto; la pieza sale de la lista |

- Admite piezas del catálogo y personales. Las reglas están en [`catalog.md`](../documentation/catalog.md).
- La pieza que no existe, es personal de otro usuario o, al moverla, no está en la lista responde 404. Si el proyecto no vale, la pieza sigue en la lista.

## Fotos

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/cars/{carId}/photos` | — | 200 con las fotos del coche, incluidas las de sus proyectos |
| `POST /api/cars/{carId}/photos` | formulario con la foto | 201 con los datos de la foto |
| `GET /api/projects/{projectId}/photos` | — | 200 con las fotos del proyecto |
| `POST /api/projects/{projectId}/photos` | formulario con la foto | 201 con los datos de la foto |
| `GET /api/photos/{id}` | — | 200 con los datos de la foto |
| `GET /api/photos/{id}/image` | — | 200 con la imagen, de 2048 píxeles de lado como máximo |
| `GET /api/photos/{id}/thumbnail` | — | 200 con la imagen reducida, de 640 píxeles de lado como máximo |
| `PUT /api/photos/{id}` | `stage`, `takenOn` | 200 con los datos actualizados; la imagen no se puede cambiar |
| `DELETE /api/photos/{id}` | — | 204; el borrado es definitivo |

- El formulario es `multipart/form-data` con `file`, `stage` y `takenOn`.
- `stage`: `BEFORE`, `DURING` o `AFTER`. `takenOn`: día en que se hizo la foto, como `2026-03-14`; no puede ser futuro.
- `file`: JPEG o PNG de 10 MB y 25 megapíxeles como máximo. Si no vale, responde 400, o 413 si pesa demasiado.
- El servidor no guarda el archivo recibido, sino una copia en JPEG sin sus datos ocultos (como el lugar donde se hizo). Entre ellos está el giro de la cámara: el cliente debe enviar la foto ya derecha.
- Las listas van de la foto más reciente a la más antigua. Las respuestas añaden `id`, `carId`, `projectId`, `projectName`, `width`, `height` y `createdAt`.
- Las imágenes también exigen la cabecera `Authorization`, y la copia que guarda el navegador solo sirve para esa sesión. Lo que no existe o es de otro usuario responde 404.

## Perfiles y builds compartidos

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/profile` | — | 200 con `profile` (`null` si no lo ha creado) y `moderator` |
| `PUT /api/profile` | `username`; `bio`, opcional | 200 con el perfil creado o actualizado; 409 si el nombre ya está en uso |
| `DELETE /api/profile` | — | 204; deja también de compartir todos sus proyectos |
| `GET /api/projects/{id}/sharing` | — | 200 con `shared`, `description`, `showCosts` y `removed` |
| `PUT /api/projects/{id}/sharing` | `description` y `showCosts`, opcionales | 200; comparte el proyecto o cambia lo que enseña. 409 si falta el perfil |
| `DELETE /api/projects/{id}/sharing` | — | 204; deja de compartirlo |
| `GET /api/builds` | `search`, opcional | 200 con `builds` (100 como máximo, del último al primero) y `hasMore` |
| `GET /api/builds/{id}` | — | 200 con el build; su `id` es el del proyecto |
| `GET /api/cars/{id}/similar-builds` | — | 200 con `builds` de otros usuarios con el mismo modelo (50 como máximo), cada uno con los nombres de sus `modifications` y su `budget`, y `hasMore` |
| `GET /api/projects/{id}/qr` | — | 200 con `active`, `url`, `local` y `modules` (el dibujo, fila a fila) |
| `PUT /api/projects/{id}/qr` | — | 200 con el QR creado, o el que ya tuviera; 409 si el proyecto no está compartido |
| `DELETE /api/projects/{id}/qr` | — | 204; anula el QR para siempre |
| `GET /api/public/builds/{code}` | — | 200 con el build del QR, **sin necesidad de cuenta**; sus fotos, en `/photos/{photoId}/image` y `/thumbnail` |
| `GET /api/builds/{id}/photos/{photoId}/image` | — | 200 con la imagen; también `/thumbnail` |
| `GET /api/profiles/{username}` | — | 200 con el perfil y sus builds |
| `POST /api/builds/{id}/reports` | `reason`; `details`, opcional | 204 |
| `POST /api/profiles/{username}/reports` | `reason`; `details`, opcional | 204 |
| `GET /api/moderation/reports` | — | 200 con lo denunciado; 403 si no es moderador |
| `PUT /api/moderation/builds/{id}` | `decision`: `REMOVE` o `KEEP` | 204; 403 si no es moderador |
| `PUT /api/moderation/profiles/{username}` | `decision`: `REMOVE` o `KEEP` | 204; 403 si no es moderador |

- `reason`: `OFFENSIVE`, `PERSONAL_DATA`, `STOLEN_PHOTOS`, `SPAM` u `OTHER`.
- Lo que no se comparte responde 404. Lo que el usuario intenta cambiar después de una retirada responde 403.
- Qué se enseña y qué no: ver [`social.md`](../documentation/social.md).

Los QR llevan dentro la dirección de la web, `WEB_URL` en `.env` (por defecto, `http://localhost:5173`). `local` indica que esa dirección solo funciona en tu ordenador o en tu red. Al publicar la web, pon la suya: los QR impresos antes no servirán.

Para ser moderador, regístrate en la app o la web, pon tu correo en `MODERATOR_EMAILS` dentro de `.env` y reinicia la API. Las denuncias aparecen entonces en «Mi perfil».

## Ayudas de IA

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/ai` | — | 200 con `available` (si este servidor tiene la IA activada), `subscriptionRequired`, `subscription` y `store` (ver «Suscripción a la IA») |
| `POST /api/projects/{id}/ai/suggestions` | `goal`; `budget`, opcional | 200 con `advice`, `suggestions`, `total` y `overBudget` |
| `POST /api/projects/{id}/ai/summary` | — | 200 con `summary` |

- **Son opcionales y están apagadas** mientras `ANTHROPIC_API_KEY` esté vacía en `.env`. Así no se gasta nada: responden 503, la app y la web avisan, y el resto funciona igual.
- **Para activarlas**, crea una cuenta y una clave en <https://platform.claude.com>, pégala en `ANTHROPIC_API_KEY` y reinicia la API. Desde entonces **cada petición cuesta dinero** (cálculo sin medir: unos 5 céntimos con Claude Opus 5.6). Si tu ordenador ya tiene una variable de entorno con ese nombre, también las activa.
- Son solo para suscriptores: sin suscripción responden 402. Para probar la IA en tu ordenador sin Google Play, pon `AI_SUBSCRIPTION_REQUIRED=false`; no lo hagas en un servidor público, porque cualquiera gastaría tu dinero.
- Además del límite del plan, cada usuario puede hacer 20 peticiones al día (`AI_DAILY_LIMIT`); después responde 429. En el límite diario cuentan también las que fallan. `AI_MODEL` cambia el modelo.
- Las ideas solo contienen piezas del catálogo o personales del usuario. La IA elige cuáles, cuántas y por qué; nombres, precios y totales salen de la base de datos. No se añade nada al proyecto: para eso está `POST /api/projects/{projectId}/parts`.
- `overBudget` es lo que el total supera a `budget`; 0 si no lo supera o no se indicó.
- Se envían a Anthropic la marca, el modelo, el año y el motor del coche, el proyecto con sus modificaciones y costes, el objetivo y las piezas disponibles. No se envían el correo, la matrícula, las notas ni las fotos. Con este modelo, Anthropic conserva los datos 30 días.
- Si el proyecto no existe o es de otro usuario, responde 404. No se guardan ni las preguntas ni las respuestas.

## Suscripción a la IA

| Plan | Precio al mes | Peticiones por mes pagado | Producto en Google Play |
|---|---|---|---|
| Básico | 4,99 € | 30 (`AI_BASIC_LIMIT`) | `ai_basic` |
| Premium | 9,99 € | 70 (`AI_PREMIUM_LIMIT`) | `ai_premium` |

| Petición | Datos | Respuesta |
|---|---|---|
| `PUT /api/ai/subscription` | `purchaseToken`, el que Google Play da a la app | 200 con `plan`, `monthlyLimit`, `remaining`, `until`, `renews` y `nextPlan` |

- La paga el usuario en la app con Google Play. El servidor no ve datos de pago: pregunta a Google si la compra es válida y solo entonces da acceso. La web usa la misma suscripción.
- Rechaza con 409 las compras de otra cuenta, sin pagar o terminadas. Si Google no responde, 503; quien ya tenía acceso lo conserva hasta la fecha pagada.
- Cada pago empieza un mes con todas las peticiones. Las que no se gastan se pierden y las que fallan no se descuentan. Al agotarlas, la IA responde 429.
- Subir de plan se paga en el momento y empieza otro mes. Bajar de plan se aplica al renovarse.
- El servidor vuelve a preguntar a Google como mucho cada hora de uso, así que una devolución puede tardar una hora en notarse.

**Para activarla:**

1. Crea una cuenta en [Google Play Console](https://play.google.com/console) (25 $, una sola vez) y configura los cobros.
2. Sube la app y crea las suscripciones `ai_basic` y `ai_premium`, cada una con un plan básico mensual que se renueve solo. **Los precios se ponen ahí**; la app enseña los que tenga Google Play.
3. Crea una cuenta de servicio y dale permisos sobre pedidos y suscripciones, como explica [la guía de Google](https://developers.google.com/android-publisher/getting_started). Descarga su clave en JSON y guárdala fuera del repositorio.
4. Escribe la ruta de ese archivo en `GOOGLE_PLAY_CREDENTIALS`, dentro de `.env`, y reinicia la API. Sin ella, nadie puede suscribirse.
5. Antes de publicar, compra con una cuenta de prueba de Google Play, que no paga.

## Pruebas

Con Docker abierto: `.\mvnw.cmd test` en Windows o `./mvnw test` en macOS y Linux. Usan un MySQL temporal propio (Testcontainers), así que no tocan tus datos y no necesitan `.env`.

## Si algo falla

- **`Falta JWT_SECRET o tiene menos de 32 caracteres`:** escribe en `.env`, detrás de `JWT_SECRET=`, al menos 32 caracteres al azar. Si la cambias más adelante, todos tendrán que volver a iniciar sesión.
- **`docker` se queda esperando sin responder:** Docker Desktop no ha terminado de arrancar. Pulsa `Ctrl+C`, reinícialo y espera a que ponga «Engine running».
- **`ports are not available` o el puerto 3306 u 8080 está ocupado:** quizá ya tienes otro MySQL. Cambia `DB_PORT` (por ejemplo, a `13306`) o `SERVER_PORT` en `.env` y repite los pasos 2 y 3.
- **`Access denied` después de cambiar una contraseña en `.env`:** MySQL solo lee las contraseñas al crear la base de datos. `docker compose down -v` la borra **con todos sus datos** y el paso 2 la crea de nuevo.

## Normas

- `.env` contiene contraseñas y está en `.gitignore`: no lo subas nunca.
- El esquema solo se cambia con migraciones Flyway en `src/main/resources/db/migration` (`V1__descripcion.sql`, `V2__...`).
