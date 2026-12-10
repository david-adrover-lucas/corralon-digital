-- Permite órdenes directas desde el catálogo, sin cotización asociada.
-- El precio unitario de item_orden guarda el precio confirmado al comprar.
-- id_oferta conserva qué publicación originó la compra; RESTRICT protege el historial.
ALTER TABLE orden_proveedor
    MODIFY COLUMN id_cotizacion INT(11) NULL;

ALTER TABLE item_orden
    ADD COLUMN id_oferta INT(11) NULL AFTER id_producto,
    ADD KEY fk_item_orden_oferta (id_oferta),
    ADD CONSTRAINT fk_item_orden_oferta
        FOREIGN KEY (id_oferta) REFERENCES oferta_proveedor (id_oferta)
        ON DELETE RESTRICT;
