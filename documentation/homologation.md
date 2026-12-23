# Guía de ITV y homologación

Dice, para cada pieza o modificación, si suele ser una reforma que hay que tramitar en la ITV y qué papeles piden. Es una **orientación, no un consejo legal**: la app y la web lo avisan siempre y mandan a preguntar en la ITV. Solo vale para turismos (categoría M1) matriculados en España.

## Fuentes

Consultadas el 23 de diciembre de 2026:

- [Manual de Reformas de Vehículos](https://www.aeca-itv.com/wp-content/uploads/2026/02/Manual-de-Reformas-de-Vehiculos-Revision-7-Correcion-2.pdf), revisión 7ª, corrección 2ª, sección I. Es el documento del Ministerio de Industria, descargado de la web de la asociación de las ITV (AECA-ITV).
- [Real Decreto 866/2010](https://www.boe.es/eli/es/rd/2010/07/02/866/con).
- [Resolución de 27 de enero de 2026](https://www.boe.es/diario_boe/txt.php?id=BOE-A-2026-2709), que aprueba esa corrección, en vigor desde el 6 de febrero de 2026.

## Criterio

- `REFORM` («Suele ser reforma»): el Manual lo recoge como reforma.
- `DEPENDS` («Depende»): el Manual pone condiciones o no nombra la pieza. Ante la duda, siempre este.
- `NOT_REFORM` («No suele ser reforma»): el Manual lo excluye, o no cambia ninguna característica del coche.
- Cuando el Manual no nombra una pieza, el texto lo dice.
- Los papeles y los códigos salen de la ficha de cada reforma. No añadir nada de memoria ni de foros o tiendas.

## Contenido

- Archivo: `buildmycar-api/src/main/resources/catalog/homologation.json`. La API lo lee al arrancar; no se guarda en la base de datos. Si hay un error, no arranca e indica en qué apartado.
- `words` son las palabras que relacionan el nombre de una pieza con su apartado, sin distinguir mayúsculas, tildes ni plurales. Gana la primera palabra reconocida del nombre y, si empatan, la más larga: «Reloj de presión de turbo» es un reloj y «Pintura para pinzas» es pintura. Una palabra no puede estar en dos apartados.
- Si no se reconoce la pieza, se responde «Consulta con tu ITV»; nunca se adivina por la categoría.
- Al añadir piezas al catálogo, una prueba comprueba que la guía las reconoce todas. Si falla, añade la palabra que falte.

## Mantenimiento

El Manual cambia cada pocos años. Al revisar la guía: comprueba si hay una revisión nueva, repasa cada apartado con su ficha y actualiza `checkedOn` y `sources`.
