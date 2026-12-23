---
name: actualizar-catalogo
description: Cómo añadir, corregir o quitar piezas del catálogo oficial de BuildMyCar (parts.csv) y comprobar sus precios, distinguiendo los vistos en una tienda de los estimados. Úsala cuando se pidan piezas, marcas o precios nuevos en el catálogo.
---

# Actualizar el catálogo

Archivo: `buildmycar-api/src/main/resources/catalog/parts.csv`. Lee antes `documentation/catalog.md`, que explica las columnas y los límites.

## Precio visto o estimado

La app marca como «estimado» todo precio sin fecha, así que la fecha es una promesa al usuario.

| | `price` | `priceCheckedOn` | `url` |
|---|---|---|---|
| **Visto** | El que muestra la tienda | El día en que lo has visto | La página exacta de esa pieza |
| **Estimado** | Aproximado | Vacío | Vacío o un enlace informativo |

- Pon fecha solo si has abierto la página y has visto el precio de esa misma pieza. No basta con recordarlo ni con el resumen de un buscador.
- Precio en euros, con IVA y por unidad. Si la tienda vende un juego, divídelo solo si las piezas son iguales; si no, indica en el nombre que es un kit.
- Si no puedes abrir la página, deja el precio como estimado. Nunca inventes una fecha ni un enlace.
- Si cambias un precio visto, actualiza también la fecha y el enlace.

## Pasos

1. Busca si la pieza ya está. La marca y el nombre juntos no se pueden repetir, aunque cambien las mayúsculas.
2. Edita solo las líneas necesarias. Conserva la primera línea, el punto y coma, el formato UTF-8 y las tildes.
3. Ten en cuenta que al arrancar la API deja el catálogo igual que el archivo: una línea quitada se borra para todos, y cambiar la marca o el nombre equivale a borrar la pieza y crear otra. Los proyectos y las piezas personales no cambian. Quita piezas solo si te lo han pedido.
4. Elige las piezas una a una. No copies catálogos enteros de tiendas ni conectes servicios externos sin la aprobación del propietario.
5. Comprueba el archivo en `buildmycar-api/`, con Docker abierto (en Windows, `.\mvnw.cmd`). Si una línea está mal, el error dice cuál:

   ```
   ./mvnw test "-Dtest=CatalogFileTests,PartApiTests"
   ```

6. Cuenta de nuevo las piezas totales, vistas y estimadas, y corrige las cifras en `documentation/catalog.md` y `STATUS.md`.
7. Al terminar, di cuántas piezas has añadido, cambiado o quitado, y cuáles tienen un precio estimado.
