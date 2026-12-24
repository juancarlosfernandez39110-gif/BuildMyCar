# Coche en 3D

- El coche es un **diseño propio y genérico** por tipo de carrocería (9 tipos), sin logotipos ni rasgos de una marca. Lo eligió el propietario el 2026-12-23: los modelos de coches reales cuestan dinero y necesitan permiso de cada marca. No añadir modelos descargados.
- La forma se calcula en `buildmycar-web/src/car3d/`: las medidas de cada carrocería están en `bodies.ts`; las ventanas, faros y juntas, en `artwork.ts`.
- La carrocería sale de la lista de marcas y modelos (`GET /api/car-models`). Si el modelo no está, se usa la berlina. El usuario puede cambiarla.
- Algunos coches tienen **su propio dibujo**, pedido por el propietario el 2026-12-24, que los quiere todos: se añaden por tandas. Los que hay, con su generación, están en `models/modelOf.ts`. Son nuestros, hechos a mano con medidas públicas, y reconocibles, pero **sin logotipos** ni nombres. El diseño de un coche real puede estar protegido: revisarlo antes de publicar la app.
- El dibujo propio sale por la marca y el modelo, sea cual sea el año del coche, y solo con su carrocería: un A4 «Familiar» usa la genérica. También la usa si el modelo nombra otra generación («Golf 4», «325i E30»). El texto bajo el coche dice qué versión es.
- Para añadir otro coche: marca, modelo y texto en `models/modelOf.ts`, y medidas y rasgos (faros, parrilla, pilotos, ventanillas) en un archivo nuevo de `models/`, como `seatLeon.ts` (compacto), `audiA4.ts` (berlina) o `seatAteca.ts` (SUV, con `cladding` y `rails`), `audiTt.ts` (dos puertas) o `mazdaMx5.ts` (descapotable), dado de alta en `models/designs.ts`. Lo común a todos está en `models/style.ts`. Después, `npm run build:app`.
- El color y la carrocería elegidos se guardan **con el coche, en la cuenta** (`cars.color` y `cars.body`, con `PUT /api/cars/{id}/look`), y se ven igual en la web y en la app. Al cambiar la marca o el modelo, la carrocería vuelve a ser la del modelo.
- Colores: `BLUE`, `RED`, `WHITE`, `SILVER`, `BLACK`, `GREEN` y `AMBER`. Están en `CarColor` (API) y en `look.ts` (web); añadir uno exige cambiar los dos y `npm run build:app`.
- La app Android abre el mismo visor, incluido en `BuildMyCar/app/src/main/assets/car3d/`, sin conexión. Tras cambiar `src/car3d/`, ejecutar `npm run build:app` en `buildmycar-web` y guardar el resultado.

## Modificaciones en el 3D

- El coche enseña las modificaciones de todos sus proyectos (`GET /api/cars/{carId}/modifications`), con tres vistas: «De serie», «Instalado» y «Con lo previsto» (instalado, comprado y planificado; es la inicial). Las descartadas no salen. Si dos cambian lo mismo, manda la planificada sobre la comprada, y esta sobre la instalada.
- Las piezas son **genéricas**, sin copiar una marca, y la pantalla lo dice. No se guarda nada nuevo: se reconocen por la categoría y el nombre, con las reglas de `src/car3d/kit/kit.ts`.
- Se ven: llantas (color y pulgadas, si el nombre los dice), rebaje o elevación, separadores, alerón, splitter, taloneras, difusor, kit de carrocería, aletines, colas de escape y pinzas o equipo de frenos. Lo demás se lista como «No se ve en el 3D».
- Las formas están en `kit/parts.ts` y se calculan con las medidas de cada carrocería. Al añadir una pieza: regla y prueba en `kit.ts`, forma en `parts.ts` y `npm run build:app`.
