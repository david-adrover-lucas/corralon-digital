# Reglas de precios promocionales

## Propósito

Este documento define cómo funcionarán las promociones que un proveedor aplica a un producto que ya publicó. Sirve como contrato funcional para diseñar la migración, los endpoints y las pantallas.

## Diferencia entre publicación, promoción y beneficio

- **Publicación de producto:** vincula proveedor y producto, y guarda el precio base, el stock y si está activo. En el código actual corresponde a `OfertaProveedor`.
- **Promoción:** condición temporal o por volumen que modifica el precio de una publicación. No crea otra publicación ni cambia su precio base.
- **Beneficio:** condición general de una empresa. La entidad `Beneficio` no representa promociones por producto y queda fuera de este alcance.

## A quién se aplica

Cada promoción pertenece a una publicación concreta (`id_oferta`). Por esa relación se conocen el proveedor, el producto, el precio base, el stock y la unidad de venta.

La unidad se obtiene del producto publicado y se muestra como solo lectura. El comprador no puede cambiarla para obtener otro tramo. Por ejemplo, una promoción de cemento se calcula en bolsas si esa es la unidad de publicación.

## Condición de la promoción

Una promoción puede ser:

1. **Sin mínimo:** el precio promocional se aplica a cualquier cantidad durante la vigencia.
2. **Por cantidad:** se aplica al alcanzar un mínimo de unidades del producto publicado.
3. **Por importe de línea:** se aplica al alcanzar un importe mínimo de ese producto en la compra. El importe se calcula con el precio base y la cantidad de esa línea, antes del descuento.

Una promoción puede tener uno o varios **tramos**. Cada tramo define su mínimo y uno de estos beneficios:

- **Descuento porcentual:** se resta un porcentaje al precio base por unidad.
- **Precio promocional por unidad:** reemplaza el precio base por un precio menor por unidad.

El sistema elige el tramo de mayor mínimo que cumpla la compra. Así se pueden configurar, por ejemplo, distintos precios a partir de 10, 50 y 100 bolsas.

El tramo sin mínimo se representa con mínimo cero. Para que el esquema sea claro, cada promoción elige un solo eje de condición (`CANTIDAD` o `IMPORTE_LINEA`) y todos sus tramos usan ese mismo eje.

El mínimo de importe se evalúa por producto y proveedor, no sobre el total del carrito. Las promociones sobre el importe global del carrito quedan fuera de esta primera versión porque requieren reglas de compra a nivel de pedido.

## Vigencia y estado

La promoción tiene fecha y hora de inicio, y una fecha y hora de fin opcional. El inicio está incluido y el fin está excluido: `inicio <= ahora < fin`. Si no hay fin, no vence por fecha.

El proveedor puede pausar o reactivar una promoción. La pantalla calcula el estado para evitar inconsistencias:

| Estado mostrado | Regla |
| --- | --- |
| Vencida | Se alcanzó la fecha y hora de fin. |
| Pausada | El proveedor la desactivó y todavía no venció. |
| Programada | Está activa, pero aún no llegó el inicio. |
| Vigente | Está activa y la hora actual está dentro de su vigencia. |
| Producto no disponible | La publicación del producto está inactiva. |

Una promoción vencida no se borra; se conserva como historial. Reactivarla no cambia sus fechas automáticamente.

## Persistencia

La migración `V11__promociones_por_producto.sql` crea:

- `promocion_oferta`: publicación asociada, eje de condición, descripción, vigencia y marca activa/pausada;
- `tramo_promocion_oferta`: mínimo de cantidad o importe de línea, tipo de beneficio y valor.

La unidad no se duplica en estas tablas: se obtiene de la publicación y su producto. La base valida que el tramo tenga un solo mínimo, que los porcentajes estén entre 0 y 100, que los precios promocionales sean positivos y que la fecha final sea posterior a la inicial. La aplicación tendrá que validar que el eje de cada tramo coincida con su promoción, que el precio promocional sea menor al precio base y que no se superpongan promociones para una publicación.

La relación con la publicación restringe su eliminación cuando ya tiene promociones, para no perder el historial. En ese caso, la publicación deberá desactivarse en lugar de borrarse.

## Validaciones

- La promoción solo puede apuntar a una publicación propiedad del proveedor autenticado.
- La publicación y la empresa proveedora deben estar habilitadas para vender.
- El precio base debe ser mayor que cero.
- El porcentaje debe ser mayor que cero y no superar el 100 %; el resultado no puede producir un precio negativo.
- El precio promocional unitario debe ser mayor que cero y menor que el precio base vigente.
- Los mínimos deben ser positivos, salvo el tramo inicial sin mínimo, que usa cero.
- La cantidad se interpreta en la unidad del producto publicado. Los cálculos de cantidad admiten hasta cuatro decimales; los importes y precios, dos decimales.
- La vigencia final debe ser posterior a la inicial.
- Una publicación no puede tener dos promociones con períodos superpuestos. Una promoción puede tener varios tramos, pero cada tramo debe tener un mínimo distinto y creciente.
- Los descuentos no se acumulan entre promociones.

## Cálculo de precio

El backend vuelve a calcular la promoción al confirmar una compra; nunca confía en el precio enviado por el navegador.

1. Valida publicación, estado, stock, cantidad y vigencia dentro de la transacción de compra.
2. Encuentra el tramo que corresponde a la cantidad o al importe de la línea.
3. Calcula el precio promocional unitario y lo redondea a dos decimales con redondeo comercial (`HALF_UP`).
4. Calcula el subtotal con el precio unitario confirmado y la cantidad.
5. Descuenta stock solo según las reglas transaccionales existentes.

El proveedor debe ajustar o pausar una promoción de precio fijo antes de reducir el precio base hasta un valor igual o menor al precio promocional.

## Qué verá el comprador

En el catálogo y el detalle del producto se muestra:

- precio base por unidad;
- precio promocional o descuento;
- condición y tramo que lo habilita;
- unidad de medida;
- fecha de vencimiento, si tiene.

Al cambiar la cantidad, la interfaz puede mostrar una estimación del precio aplicable. El precio definitivo siempre lo valida el backend al confirmar la compra.

## Precio conservado en el pedido

Cada ítem de la orden debe conservar una copia del precio acordado, independiente de cambios posteriores en la publicación o la promoción:

- precio base unitario al confirmar;
- precio promocional unitario confirmado;
- cantidad y unidad;
- descuento aplicado;
- descripción o datos básicos de la regla aplicada;
- subtotal final.

La migración `V12__snapshot_precio_promocion_item_orden.sql` agrega a `item_orden` el precio base unitario, el descuento total de la línea, la referencia a la promoción y una descripción de la regla que se aplicó. El campo `precio_unitario` existente conserva el precio unitario final. Para las órdenes anteriores se copia ese precio como precio base, ya que fueron creadas antes de aplicar promociones.

La promoción de esta primera versión se aplica a la compra directa desde el catálogo. Las cotizaciones quedan excluidas porque ya guardan el precio unitario propuesto por el proveedor; aplicarles otra promoción podría descontar dos veces.

## Organización de pantallas al implementarlo

La pantalla actual llamada **Mis ofertas** gestiona publicaciones de productos. Para no perder esa función, se separará en:

- **Productos publicados:** productos, precio base y stock;
- **Mis ofertas:** promociones asociadas a esos productos.

La administración de beneficios generales se mantiene fuera de este desarrollo.
