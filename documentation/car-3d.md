# Coche en 3D

- El coche es un **diseño propio y genérico** por tipo de carrocería (9 tipos), sin logotipos ni rasgos de una marca. Lo eligió el propietario el 2026-12-23: los modelos de coches reales cuestan dinero y necesitan permiso de cada marca. No añadir modelos descargados ni copiar un coche real.
- La forma se calcula en `buildmycar-web/src/car3d/`: las medidas de cada carrocería están en `bodies.ts`; las ventanas, faros y juntas, en `artwork.ts`.
- La carrocería sale de la lista de marcas y modelos (`GET /api/car-models`). Si el modelo no está, se usa la berlina. El usuario puede cambiarla.
- El color y la carrocería elegidos se guardan **solo en el dispositivo**, no en la base de datos.
- La app Android abre el mismo visor, incluido en `BuildMyCar/app/src/main/assets/car3d/`, sin conexión. Tras cambiar `src/car3d/`, ejecutar `npm run build:app` en `buildmycar-web` y guardar el resultado.
