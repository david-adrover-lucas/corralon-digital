-- Permite retirar una solicitud publicada sin borrar cotizaciones ni ordenes historicas.
ALTER TABLE solicitud_cotizacion
    ADD COLUMN estado VARCHAR(20) NOT NULL DEFAULT 'PUBLICADA';

-- Las solicitudes con una cotizacion aceptada ya estan cerradas.
UPDATE solicitud_cotizacion s
SET s.estado = 'CERRADA'
WHERE EXISTS (
    SELECT 1
    FROM cotizacion_proveedor c
    WHERE c.id_solicitud = s.id_solicitud
      AND c.estado = 'ACEPTADA'
);
