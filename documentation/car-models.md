# Marcas y modelos sugeridos

Al añadir o editar un coche, la app y la web sugieren marcas y, según la marca, sus modelos. Son una ayuda: el usuario puede escribir otros, y el coche guarda la marca y el modelo como texto.

## Lista

- Propia y gratuita, sin copiarla de otra fuente ni conectarse a servicios externos. Hecha de memoria, con los nombres habituales en España: puede faltar algún modelo.
- Archivo: `buildmycar-api/src/main/resources/catalog/cars.csv`. La API lo lee al arrancar; no se guarda en la base de datos. Si una línea tiene un error, no arranca e indica cuál es.
- Se puede editar con Excel. Guardar siempre como **CSV UTF-8**. Las marcas y los modelos se ofrecen en el orden del archivo.

Columnas, separadas por punto y coma y con la primera línea sin cambios:

| Columna | Contenido |
|---|---|
| `brand` | Marca, hasta 50 caracteres, escrita igual en todas sus líneas |
| `model` | Modelo, hasta 100 caracteres. La marca y el modelo juntos no se pueden repetir |
| `body` | Carrocería más habitual: `HATCHBACK` (compacto o urbano), `SEDAN` (berlina), `ESTATE` (familiar), `SUV`, `COUPE`, `CONVERTIBLE` (descapotable), `MPV` (monovolumen), `VAN` (furgoneta) o `PICKUP` |

## Búsqueda

Se busca sin distinguir mayúsculas, tildes, espacios ni guiones («mx5» encuentra «MX-5»). Si la lista no llega, el formulario funciona igual, sin sugerencias.
