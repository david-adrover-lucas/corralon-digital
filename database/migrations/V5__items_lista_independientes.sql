-- Los materiales solicitados pueden no existir en el catálogo de productos.
ALTER TABLE item_lista
    MODIFY COLUMN id_producto INT(11) NULL,
    ADD COLUMN nombre_producto VARCHAR(200) NULL AFTER id_producto,
    ADD COLUMN id_unidad INT(11) NULL AFTER nombre_producto,
    ADD KEY fk_item_lista_unidad (id_unidad),
    ADD CONSTRAINT fk_item_lista_unidad
        FOREIGN KEY (id_unidad) REFERENCES unidad_medida (id_unidad);
