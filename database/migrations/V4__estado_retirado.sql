-- Estado terminal para pedidos que el comprador retira presencialmente.
ALTER TABLE orden_proveedor
    MODIFY COLUMN estado ENUM(
        'PENDIENTE', 'CONFIRMADO', 'EN_PREPARACION', 'EN_CAMINO',
        'ENTREGADO', 'CANCELADO', 'RECHAZADO', 'RETIRADO'
    ) NOT NULL DEFAULT 'PENDIENTE';

ALTER TABLE historial_estado_orden
    MODIFY COLUMN estado ENUM(
        'PENDIENTE', 'CONFIRMADO', 'EN_PREPARACION', 'EN_CAMINO',
        'ENTREGADO', 'CANCELADO', 'RECHAZADO', 'RETIRADO'
    ) NOT NULL;
