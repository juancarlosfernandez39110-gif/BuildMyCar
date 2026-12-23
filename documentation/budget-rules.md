# Reglas de presupuesto

## Conceptos por modificación

- Coste previsto: lo que el usuario estima gastar.
- Coste real: lo que finalmente pagó (puede estar vacío mientras no se compre).
- Cantidad: número de unidades (por defecto 1).

## Totales

- Total previsto = suma de (coste previsto × cantidad) de las modificaciones no descartadas.
- Total gastado = suma de (coste real × cantidad) de las modificaciones compradas o instaladas, y de las descartadas que tengan coste real (lo ya pagado sigue contando).
- Restante = total previsto − total gastado.
- % usado = total gastado / total previsto × 100. Nunca dividir entre cero.
- Totales por proyecto, por categoría y por coche.

## Técnicas

- Java: `BigDecimal`. MySQL: `DECIMAL`. Nunca `float` ni `double`.
- Definir escala y modo de redondeo en un único lugar y reutilizarlo.
- Moneda inicial: EUR. Los importes se guardan sin símbolo.

## Histórico

Al añadir una pieza del catálogo a un proyecto, copiar su precio como coste previsto inicial (snapshot).
Cambiar después el precio en el catálogo no altera proyectos existentes.
