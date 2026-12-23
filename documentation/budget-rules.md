# Reglas de presupuesto

## Conceptos por modificación

- Coste previsto: lo que el usuario estima gastar.
- Coste real: lo que finalmente pagó (puede estar vacío mientras no se compre).
- El coste real es obligatorio para pasar una modificación a PURCHASED o INSTALLED, y no se puede vaciar mientras siga en uno de esos estados. Puede ser 0 (por ejemplo, una pieza regalada). Se valida en el backend.
- En PLANNED no se admite coste real: todavía no se ha pagado nada.
- Al pasar a DISCARDED se conserva el coste real que hubiera.
- Los dos costes son por unidad.
- Cantidad: número de unidades (por defecto 1).

## Totales

- Total previsto = suma de (coste previsto × cantidad) de las modificaciones no descartadas.
- Total gastado = suma de (coste real × cantidad) de las modificaciones compradas o instaladas, y de las descartadas que tengan coste real (lo ya pagado sigue contando).
- Margen del presupuesto = total previsto − total gastado. Puede ser negativo.
- Falta por comprar = suma de (coste previsto × cantidad) de las modificaciones en estado PLANNED.
- Mostrar siempre los dos datos juntos, con esos nombres; no usar "restante" a secas.
- % usado = total gastado / total previsto × 100. Se redondea a un decimal. Si el total previsto es cero no se calcula: la app muestra «Sin coste previsto».
- Totales por proyecto, por categoría y por coche.
- El mantenimiento (aceite, ITV, seguro...) no entra en estas cifras: se suma aparte, según `maintenance.md`.

Ejemplo: dos piezas previstas a 100 € y una de ellas comprada por 150 €. Total previsto 200 €, total gastado 150 €, margen del presupuesto 50 €, falta por comprar 100 €. Como falta por comprar supera al margen en 50 €, el proyecto acabará 50 € por encima de lo previsto.

## Técnicas

- Java: `BigDecimal`. MySQL: `DECIMAL`. Nunca `float` ni `double`.
- Escala y redondeo se definen solo en `Money` (`buildmycar-api`).
- Los totales los calcula la API en cada petición y no se guardan; los clientes solo los muestran.
- Moneda inicial: EUR. Los importes se guardan sin símbolo.

## Histórico

Al añadir una pieza del catálogo a un proyecto, copiar su precio como coste previsto inicial (snapshot).
Cambiar después el precio en el catálogo no altera proyectos existentes.
