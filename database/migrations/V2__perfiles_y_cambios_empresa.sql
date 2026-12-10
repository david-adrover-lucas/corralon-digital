-- Amplía el perfil personal y conserva una copia auditable de los cambios comerciales solicitados.
ALTER TABLE usuario
    ADD COLUMN foto_perfil VARCHAR(255) NULL AFTER direccion;

CREATE TABLE solicitud_cambio_empresa (
    id_solicitud_cambio INT NOT NULL AUTO_INCREMENT,
    id_empresa INT NOT NULL,
    id_usuario_solicitante INT NOT NULL,
    razon_social VARCHAR(200) NOT NULL,
    cuit VARCHAR(13) NOT NULL,
    condicion_iva ENUM('RESPONSABLE_INSCRIPTO','MONOTRIBUTO','EXENTO','CONSUMIDOR_FINAL') NOT NULL,
    email_comercial VARCHAR(150) NULL,
    telefono_comercial VARCHAR(30) NULL,
    direccion_fiscal VARCHAR(200) NOT NULL,
    direccion_comercial VARCHAR(200) NULL,
    representante_legal VARCHAR(150) NOT NULL,
    estado ENUM('PENDIENTE','APROBADA','RECHAZADA') NOT NULL DEFAULT 'PENDIENTE',
    fecha_solicitud DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_admin_resolutor INT NULL,
    fecha_resolucion DATETIME NULL,
    motivo_resolucion VARCHAR(255) NULL,
    id_empresa_pendiente INT GENERATED ALWAYS AS (
        CASE WHEN estado = 'PENDIENTE' THEN id_empresa ELSE NULL END
    ) STORED,
    PRIMARY KEY (id_solicitud_cambio),
    UNIQUE KEY uk_cambio_empresa_pendiente (id_empresa_pendiente),
    KEY idx_cambio_empresa_estado_fecha (estado, fecha_solicitud),
    KEY idx_cambio_empresa_empresa_fecha (id_empresa, fecha_solicitud),
    CONSTRAINT fk_cambio_empresa_empresa FOREIGN KEY (id_empresa) REFERENCES empresa (id_empresa),
    CONSTRAINT fk_cambio_empresa_solicitante FOREIGN KEY (id_usuario_solicitante) REFERENCES usuario (id_usuario),
    CONSTRAINT fk_cambio_empresa_admin FOREIGN KEY (id_admin_resolutor) REFERENCES usuario (id_usuario),
    CONSTRAINT chk_cambio_empresa_cuit CHECK (cuit REGEXP '^[0-9]{2}-[0-9]{8}-[0-9]{1}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
