# buildmycar-web

Aplicación web de BuildMyCar: React, TypeScript y Vite. Usa la misma API, las mismas cuentas y los mismos datos que la app Android.

## Necesitas

- **Node.js 22.22.2** o superior dentro de la versión 22, o la 24.15 o superior (`node -v`). Se descarga en <https://nodejs.org>.
- **La API en marcha**: sigue los pasos de [`buildmycar-api/README.md`](../buildmycar-api/README.md).

## Abrir la web

Ejecuta los comandos desde la carpeta `buildmycar-web`. En Windows (PowerShell), escribe `npm.cmd` en vez de `npm`: PowerShell suele bloquear `npm`. La API sigue en su propia ventana, así que abre otra.

1. Instala lo necesario, solo la primera vez y cuando cambie `package.json`:

   ```
   npm ci
   ```

2. Arranca la web:

   ```
   npm run dev
   ```

3. Abre <http://localhost:5173>. Entra con tu cuenta de la app o crea una.

Para parar la web, pulsa `Ctrl+C`.

De momento solo funciona en tu ordenador: publicarla en internet está pendiente de decidir.

## Pruebas

- `npm test` ejecuta las pruebas. No necesitan la API.
- `npm run build:app` vuelve a generar el coche en 3D que lleva dentro la app Android (`BuildMyCar/app/src/main/assets/car3d/`). Ejecútalo y guarda el resultado siempre que cambies algo de `src/car3d/`.
- `npm run build` comprueba los tipos y genera la versión final en `dist/`.

## Cómo está organizada

- `src/App.tsx`: direcciones de la web y la pantalla de cada una.
- `src/api/`: peticiones a la API y forma de los datos.
- `src/session/`: sesión del usuario.
- `src/ui/`: piezas comunes (formularios, ventanas, formatos).
- `src/styles.css`: diseño. Los colores son los de la app Android.
- `src/ui/NightCar.tsx` y `src/ui/CategoryIcon.tsx`: el taller y el coche de la entrada, y los dibujos de cada categoría. Son propios; la letra de los títulos es Saira, gratuita (licencia OFL).
- `src/video/`: el vídeo del antes y el después de un proyecto.
- El resto, una carpeta por tema: `auth`, `garage`, `project`, `modification`, `budget`, `part`, `photo`, `homologation`, `maintenance`, `ai`, `social`, `wishlist` (lista de deseos) y `car3d` (el coche en 3D, con Three.js).

El navegador pide los datos a la propia web, en `/api`, y Vite los reenvía a la API (`vite.config.ts`). Así la API no necesita permisos especiales para la web.

## Si algo falla

- **«No se puede conectar con el servidor»:** la API no está en marcha. Ábrela y pulsa «Reintentar».
- **La API usa otro puerto:** indícalo antes de arrancar la web. En PowerShell, `$env:API_URL = "http://localhost:8081"`; en macOS y Linux, `export API_URL=http://localhost:8081`.
- **`Port 5173 is already in use`:** la web ya está abierta en otra ventana. Ciérrala con `Ctrl+C`.
