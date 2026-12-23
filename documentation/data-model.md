# Modelo de datos inicial

Base de datos: `buildmycar` (MySQL 8). Cambios solo mediante migraciones Flyway versionadas.
El modelo evolucionará por fases: crear cada tabla solo cuando su fase la necesite.

## Entidades previstas por fase

- Fase 1: users, revoked_tokens (sesiones cerradas antes de caducar)
- Fase 2: cars
- Fase 3: projects, modifications
- Fase 4: (sin tablas nuevas; cálculos sobre modifications)
- Fase 5: parts (con propietario opcional; la marca es un texto de la pieza)
- Fase 6: photos, photo_files (las imágenes, aparte para que listar fotos no las lea)
- Fase 8: ai_usage (número de peticiones a la IA por usuario y día; no guarda su contenido), ai_subscriptions (plan de cada usuario, hasta cuándo está pagado y peticiones gastadas; sin datos de pago)
- Lista de deseos: wishlist_items (piezas que quiere cada usuario; reglas en `catalog.md`)
- Fase 9: profiles, shared_builds, reports, build_qr_codes (reglas en `social.md`)
- Después de la fase 9: power_gains (CV de un coche antes y después), power_gain_modifications (a qué modificaciones se debe cada mejora); reglas en `power-rules.md`
- Mantenimiento: car_mileages (últimos kilómetros de cada coche), maintenance_reminders, maintenance_records (reglas en `maintenance.md`)

## Reglas

- Cada coche pertenece a un usuario; proyectos, modificaciones y fotos se acceden siempre a través de su coche y su usuario.
- Al borrar un coche se borran su mantenimiento y sus proyectos, y al borrar un proyecto, sus modificaciones. La app avisa antes.
- Cada foto pertenece a un coche y, si se hizo para un proyecto, también a él. Al borrar el coche se borra; al borrar solo el proyecto, se queda en el coche.
- Momentos de una foto: BEFORE, DURING, AFTER. La portada de un coche o proyecto es su foto más reciente; no se guarda.
- Categorías de una modificación (lista fija): ENGINE, EXHAUST, TRANSMISSION, SUSPENSION, BRAKES, WHEELS, EXTERIOR, INTERIOR, ELECTRONICS, OTHER.
- Importes en `DECIMAL`.
- Una modificación creada desde una pieza copia su nombre, categoría y precio, y no queda enlazada a ella.
- Piezas del catálogo oficial: sin propietario y de solo lectura para usuarios. Piezas personales: con propietario.
- Estados de una modificación: PLANNED, PURCHASED, INSTALLED, DISCARDED. Al descartar se conserva el coste real, pero no el estado anterior.
- Índices solo cuando estén justificados.
- No borrar migraciones ya aplicadas: crear una migración correctiva nueva.
