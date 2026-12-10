-- Las cotizaciones pueden incluir materiales personalizados que no pertenecen al catalogo.
-- El detalle y el precio confirmado se conservan mediante id_cotizacion e item_cotizacion.
ALTER TABLE item_orden
    MODIFY COLUMN id_producto INT(11) NULL;
