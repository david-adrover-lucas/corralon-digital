-- Normaliza solicitudes historicas: una cotizacion aceptada ya genero una orden
-- y no debe seguir publicada en las listas del comprador ni de los proveedores.
UPDATE solicitud_cotizacion s
JOIN cotizacion_proveedor c ON c.id_solicitud = s.id_solicitud
SET s.estado = 'CERRADA'
WHERE c.estado = 'ACEPTADA'
  AND s.estado <> 'CANCELADA';
