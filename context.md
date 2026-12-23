# BuildMyCar — Contexto

**Qué es:** aplicación para crear, planificar y gestionar proyectos de modificación de coches.
**Público:** aficionados al tuning y a las modificaciones de coches.
**Objetivo:** que cada usuario planifique su build, controle el presupuesto y documente el progreso de forma visual.
**Idioma de la app:** español. **Moneda inicial:** EUR.
**Nombre comercial:** BuildMyCar. Eslogan y logotipo: pendientes de definir por el propietario.

## Arquitectura

Android y web → API REST → Spring Boot → MySQL.
Los clientes nunca acceden a MySQL. La API es independiente del cliente para servir a Android y a la web.

Stack completo y normas: ver `AGENTS.md`.

## Estructura del repositorio

- `BuildMyCar/` → app Android.
- `buildmycar-web/` → aplicación web (React).
- `buildmycar-api/` → backend Spring Boot.
- `documentation/` → documentación detallada (índice en `AGENTS.md`).
- `AGENTS.md`, `context.md`, `STATUS.md`, `README.md`.

## Decisiones clave (no cambiar sin autorización)

- Un usuario gestiona sus propios coches y proyectos; no hay multiempresa.
- Plataformas: Android y web, con las mismas cuentas y datos. La web usa React con TypeScript.
- Catálogo de piezas propio, cargado por el propietario y ofrecido a los usuarios. Los usuarios también pueden añadir piezas personales.
- Integraciones con catálogos o APIs externas: solo tras comprobar disponibilidad y licencia, en una fase posterior.
- La parte social (compartir builds) va al final.
- IA: Claude Opus 5.6, opcional. De momento sin activar, porque el propietario no quiere gastos. Nunca inventa piezas ni precios, y no cambia nada sin que el usuario lo pida.

## Fases

Resumen y alcance de cada una en `documentation/roadmap.md`. El estado real está en `STATUS.md`.

## Forma de trabajo

Desarrollo por fases con objetivo concreto, pruebas y resumen final. No avanzar de fase sin aprobación del propietario, que dirige las decisiones funcionales.
