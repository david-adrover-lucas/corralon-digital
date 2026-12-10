-- Fecha de referencia para las metricas diarias del panel administrativo.
ALTER TABLE orden_proveedor
    ADD COLUMN fecha_creacion DATETIME NULL;

-- Recupera la fecha historica a partir del primer evento registrado para cada orden.
UPDATE orden_proveedor o
JOIN (
    SELECT id_orden, MIN(fecha_hora) AS fecha_inicial
    FROM historial_estado_orden
    GROUP BY id_orden
) h ON h.id_orden = o.id_orden
SET o.fecha_creacion = h.fecha_inicial
WHERE o.fecha_creacion IS NULL;
