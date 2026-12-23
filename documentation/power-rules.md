# Potencia por euro

Cada mejora de potencia es de un coche y guarda los CV de antes y de después, la fecha, de dónde salen los datos y las modificaciones a las que se debe. Las cifras las pone siempre el usuario: la app no calcula ni sugiere los CV que da una pieza.

## Datos

- Potencia en CV, con un decimal como máximo. La de después puede quedar vacía hasta que se mida.
- Origen: `DYNO` (banco de potencia), `MANUFACTURER` (datos del fabricante) o `ESTIMATE` (estimación del usuario). Se muestra siempre junto a las cifras.
- Se pueden elegir modificaciones de cualquier proyecto del coche, en cualquier estado.

## Cuentas

- CV ganados = potencia de después − potencia de antes. Puede ser negativo.
- Coste = suma de (coste real × cantidad) de las modificaciones elegidas. Se lee en cada petición, así que cambia si cambia el coste de la pieza. El coste previsto no se usa.
- Si alguna pieza elegida no tiene coste real, no se da coste: la suma sería demasiado baja.
- Coste por CV = coste / CV ganados, con dos decimales.
- CV por cada 100 € = CV ganados / coste × 100, con un decimal.
- Las dos últimas no se calculan sin ganancia, sin coste o con coste cero, y la pantalla explica el motivo.
- Total del coche: de la potencia de antes de la primera mejora completa a la de después de la última, por fecha. No se suman las ganancias, porque dos mejoras medidas desde la misma potencia inicial contarían dos veces los mismos CV. Cada modificación cuenta una sola vez.
- «Tus CV más baratos» señala la mejora con menor coste por CV, si hay al menos dos que comparar.

Ejemplo: una reprogramación de 300 € sube de 150 a 180 CV, y después un escape de 600 € sube a 190 CV. La reprogramación sale a 10 € por CV (10 CV por cada 100 €) y el escape, a 60 € por CV (1,7 CV por cada 100 €). En total, 40 CV por 900 €: 22,50 € por CV.
