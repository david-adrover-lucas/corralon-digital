-- Guarda promociones de publicaciones y sus tramos de precio.
-- La unidad de cantidad se obtiene del producto de oferta_proveedor; no se duplica aquí.
-- Se restringe la eliminación de publicaciones con promociones para conservar su historial.
CREATE TABLE promocion_oferta (
    id_promocion INT(11) NOT NULL AUTO_INCREMENT,
    id_oferta INT(11) NOT NULL,
    tipo_condicion ENUM('CANTIDAD', 'IMPORTE_LINEA') NOT NULL,
    descripcion VARCHAR(255) NULL,
    fecha_inicio DATETIME NOT NULL,
    fecha_fin DATETIME NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_promocion),
    KEY idx_promocion_oferta_vigencia (id_oferta, activa, fecha_inicio, fecha_fin),
    CONSTRAINT fk_promocion_oferta_publicacion
        FOREIGN KEY (id_oferta) REFERENCES oferta_proveedor (id_oferta)
        ON DELETE RESTRICT,
    CONSTRAINT chk_promocion_vigencia
        CHECK (fecha_fin IS NULL OR fecha_fin > fecha_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tramo_promocion_oferta (
    id_tramo INT(11) NOT NULL AUTO_INCREMENT,
    id_promocion INT(11) NOT NULL,
    minimo_cantidad DECIMAL(14,4) NULL,
    minimo_importe DECIMAL(14,2) NULL,
    tipo_beneficio ENUM('PORCENTAJE', 'PRECIO_UNITARIO') NOT NULL,
    valor DECIMAL(14,2) NOT NULL,
    PRIMARY KEY (id_tramo),
    UNIQUE KEY uk_tramo_promocion_cantidad (id_promocion, minimo_cantidad),
    UNIQUE KEY uk_tramo_promocion_importe (id_promocion, minimo_importe),
    KEY idx_tramo_promocion (id_promocion),
    CONSTRAINT fk_tramo_promocion
        FOREIGN KEY (id_promocion) REFERENCES promocion_oferta (id_promocion)
        ON DELETE CASCADE,
    CONSTRAINT chk_tramo_un_solo_minimo
        CHECK (
            (minimo_cantidad IS NOT NULL AND minimo_cantidad >= 0 AND minimo_importe IS NULL)
            OR
            (minimo_importe IS NOT NULL AND minimo_importe >= 0 AND minimo_cantidad IS NULL)
        ),
    CONSTRAINT chk_tramo_valor_beneficio
        CHECK (
            (tipo_beneficio = 'PORCENTAJE' AND valor > 0 AND valor <= 100)
            OR
            (tipo_beneficio = 'PRECIO_UNITARIO' AND valor > 0)
        )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
