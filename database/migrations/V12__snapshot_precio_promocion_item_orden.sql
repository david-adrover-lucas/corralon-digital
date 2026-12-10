-- Conserva el precio de lista y el descuento de cada línea confirmada.
-- precio_unitario ya guarda el importe unitario final cobrado.
ALTER TABLE item_orden
    ADD COLUMN precio_base_unitario DECIMAL(14,2) NULL AFTER precio_unitario,
    ADD COLUMN descuento_total DECIMAL(14,2) NOT NULL DEFAULT 0.00 AFTER subtotal,
    ADD COLUMN id_promocion_aplicada INT(11) NULL AFTER id_oferta,
    ADD COLUMN promocion_aplicada VARCHAR(255) NULL AFTER descuento_total,
    ADD KEY idx_item_orden_promocion (id_promocion_aplicada),
    ADD CONSTRAINT fk_item_orden_promocion
        FOREIGN KEY (id_promocion_aplicada) REFERENCES promocion_oferta (id_promocion)
        ON DELETE RESTRICT;

-- Las órdenes anteriores no tenían descuentos promocionales; precio_unitario era el precio de lista.
UPDATE item_orden
SET precio_base_unitario = precio_unitario
WHERE precio_base_unitario IS NULL;
