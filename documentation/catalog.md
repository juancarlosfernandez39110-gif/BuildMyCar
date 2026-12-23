# Catálogo de piezas

## Decisión actual

Catálogo propio, cargado por el propietario y ofrecido a todos los usuarios. Los usuarios pueden además crear piezas personales, visibles solo para ellos.

## Contenido

- Marca, nombre, categoría (las mismas que en las modificaciones), precio de referencia en EUR y enlace opcional.
- Catálogo inicial: 85 piezas elegidas a mano, no copiadas de otro catálogo. 20 tienen un precio visto en una tienda; el resto son estimaciones sin comprobar, y la app las marca como «estimado».
- Compatibilidad por modelo: fuera de alcance inicial. Se estudiará más adelante.

## Carga de datos

- Carga inicial mediante archivos (CSV) gestionada por el propietario, no por usuarios.
- Archivo: `buildmycar-api/src/main/resources/catalog/parts.csv`. Al arrancar, la API deja el catálogo igual que el archivo: añade, actualiza y borra lo que haga falta. No toca las piezas personales ni los proyectos.
- Si una línea tiene un error, la API no arranca e indica cuál es.
- Se puede editar con Excel. Guardar siempre como **CSV UTF-8**.

Columnas, separadas por punto y coma y con la primera línea sin cambios:

| Columna | Contenido |
|---|---|
| `brand` | Marca, hasta 30 caracteres |
| `name` | Nombre, hasta 60 caracteres. La marca y el nombre juntos no se pueden repetir |
| `category` | `ENGINE`, `EXHAUST`, `TRANSMISSION`, `SUSPENSION`, `BRAKES`, `WHEELS`, `EXTERIOR`, `INTERIOR`, `ELECTRONICS` u `OTHER` |
| `price` | Precio por unidad, como `1200` o `1200,50`, sin puntos de miles |
| `priceCheckedOn` | Día en que se vio ese precio en una tienda, como `2026-12-23` o `23/12/2026`. Vacío si es una estimación |
| `url` | Enlace opcional; si el precio está comprobado, la página donde se vio |

## Fuentes externas

No integrar catálogos ni APIs externas sin comprobar antes disponibilidad y condiciones de licencia, y sin aprobación del propietario. Si se incorporan, será en una fase posterior.

## Lista de deseos

- Cada usuario guarda en su lista piezas del catálogo o personales, sin repetir. Solo la ve él.
- No cuenta en ningún presupuesto. La lista muestra el precio actual de cada pieza.
- Al pasar una pieza a un proyecto se crea una modificación planificada, de 1 unidad, con una copia de su precio, y la pieza sale de la lista.
- Si una pieza se borra, sale también de las listas. Cambiar la marca o el nombre en `parts.csv` equivale a borrarla y crear otra.

## Reglas

- Las piezas oficiales son de solo lectura para los usuarios.
- El precio del catálogo es de referencia; el usuario puede modificar el coste en su proyecto.
- Snapshot de precio al añadir una pieza a un proyecto (ver `budget-rules.md`).
