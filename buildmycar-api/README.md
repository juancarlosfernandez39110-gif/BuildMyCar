# buildmycar-api

API REST de BuildMyCar: Java 21, Spring Boot, Maven Wrapper, MySQL 8 y Flyway.

## Necesitas

- **JDK 21** o superior (`java -version`).
- **Docker Desktop** abierto (o Docker Engine en Linux). MySQL se ejecuta dentro de Docker; no hace falta instalarlo.

Maven no hay que instalarlo: lo descarga el wrapper (`mvnw`) la primera vez.

## Arrancar el servidor

Ejecuta los comandos desde la carpeta `buildmycar-api`.

1. Crea tu configuración local, solo la primera vez, y cambia las dos contraseñas en `.env`:

   | Windows (PowerShell) | macOS / Linux |
   |---|---|
   | `copy .env.example .env` | `cp .env.example .env` |

   Genera también una clave para `JWT_SECRET` y pégala en `.env`. Sin ella la API no arranca:

   | Windows (PowerShell) | macOS / Linux |
   |---|---|
   | `$b = New-Object byte[] 32; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)` | `openssl rand -base64 32` |

2. Arranca MySQL y espera a que esté listo:

   ```
   docker compose up -d --wait
   ```

3. Arranca la API:

   | Windows (PowerShell) | macOS / Linux |
   |---|---|
   | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |

4. Abre <http://localhost:8080/actuator/health>. Debe responder con `"status":"UP"`, que confirma que la API funciona y está conectada a MySQL.

Para parar la API, pulsa `Ctrl+C`. Para parar MySQL sin perder los datos, `docker compose down`.

## Usuarios y sesiones

| Petición | Datos | Respuesta |
|---|---|---|
| `POST /api/auth/register` | `email`, `password` (mínimo 8 caracteres) | 201 con `id`, `email`, `createdAt`; 409 si el correo ya existe |
| `POST /api/auth/login` | `email`, `password` | 200 con `accessToken`, `tokenType`, `expiresAt`; 401 si no coinciden |
| `POST /api/auth/logout` | — | 204; ese token deja de servir, las demás sesiones siguen abiertas |
| `GET /api/users/me` | — | 200 con el usuario del token |

Salvo registro, login y `/actuator/health`, todo exige la cabecera `Authorization: Bearer <accessToken>`; si falta o no vale, responde 401. Los errores llegan como `application/problem+json`, con el texto en `detail` y, si fallan los datos, un mensaje por campo en `errors`.

## Garaje

| Petición | Datos | Respuesta |
|---|---|---|
| `GET /api/cars` | — | 200 con la lista de coches del usuario |
| `POST /api/cars` | datos del coche | 201 con el coche creado |
| `GET /api/cars/{id}` | — | 200 con la ficha del coche |
| `PUT /api/cars/{id}` | datos del coche, completos | 200 con el coche actualizado; un campo opcional que no se envía queda vacío |
| `DELETE /api/cars/{id}` | — | 204; el borrado es definitivo |

Datos del coche: `brand`, `model`, `year` y `engine` son obligatorios; `licensePlate` y `notes`, opcionales. Las respuestas añaden `id` y `createdAt`. Si el coche no existe o es de otro usuario, responde 404.

## Pruebas

Con Docker abierto: `.\mvnw.cmd test` en Windows o `./mvnw test` en macOS y Linux. Usan un MySQL temporal propio (Testcontainers), así que no tocan tus datos y no necesitan `.env`.

## Si algo falla

- **`Falta JWT_SECRET o tiene menos de 32 caracteres`:** genera la clave como en el paso 1. Si la cambias más adelante, todos tendrán que volver a iniciar sesión.
- **El puerto 3306 u 8080 está ocupado:** cambia `DB_PORT` o `SERVER_PORT` en `.env` y repite los pasos 2 y 3.
- **`Access denied` después de cambiar una contraseña en `.env`:** MySQL solo lee las contraseñas al crear la base de datos. `docker compose down -v` la borra **con todos sus datos** y el paso 2 la crea de nuevo.

## Normas

- `.env` contiene contraseñas y está en `.gitignore`: no lo subas nunca.
- El esquema solo se cambia con migraciones Flyway en `src/main/resources/db/migration` (`V1__descripcion.sql`, `V2__...`).
