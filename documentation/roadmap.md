# Fases de BuildMyCar

Cada fase termina con algo que funciona, con pruebas, y requiere aprobación para pasar a la siguiente.

## Fase 1 — Base y usuarios
Proyecto backend, Docker, Flyway. Registro, login y logout con JWT. Aislamiento de datos por usuario.

## Fase 2 — Garaje
Varios coches por usuario: marca, modelo, año, motor, matrícula opcional, notas. Ficha del coche.

## Fase 3 — Proyectos y modificaciones
Proyectos por coche (por ejemplo "Stage 1", "Estética"). Modificaciones con nombre, categoría, estado (PLANNED, PURCHASED, INSTALLED, DISCARDED) y coste. Pantallas Android de gestión.

## Fase 4 — Presupuestos
Coste previsto frente a coste real por modificación, por categoría y por proyecto. Totales, margen del presupuesto, falta por comprar y porcentaje usado. Reglas en `budget-rules.md`.

## Fase 5 — Catálogo de piezas
Catálogo propio de marcas y piezas, con carga inicial desde archivos. Buscador. Añadir una pieza a un proyecto con snapshot de precio. Piezas personales del usuario. Detalle en `catalog.md`.

## Fase 6 — Fotos y progreso
Subida de fotos por coche y proyecto, antes y después, cronología del progreso. Diseño visual cuidado.

## Fase 7 — Aplicación web
Cliente web sobre la misma API. React con TypeScript, con lo mismo que ofrece la app Android.

## Fase 8 — IA
Ideas de piezas para un objetivo y un presupuesto, y resumen del proyecto, en la app y en la web. Solo propone piezas del catálogo o personales, con sus precios. Usa Claude (Anthropic) y es opcional: sin clave queda desactivada. Es solo para suscriptores, con dos planes mensuales que se pagan con Google Play: Básico (4,99 €) y Premium (9,99 €). Detalle en `buildmycar-api/README.md`.

## Fase 9 — Parte social
Perfil público opcional y compartir builds con otros usuarios registrados. Denuncias que revisa un moderador. Sin comentarios ni mensajes. Reglas en `social.md`.

## Fase posterior opcional
Integraciones con catálogos externos, tras comprobar disponibilidad y licencia.
