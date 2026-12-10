CREATE TABLE conversacion_soporte (
    id_conversacion INT NOT NULL AUTO_INCREMENT,
    id_usuario INT NOT NULL,
    categoria VARCHAR(20) NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'NUEVO',
    asunto VARCHAR(120) NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_conversacion),
    KEY idx_soporte_usuario (id_usuario),
    KEY idx_soporte_estado_categoria (estado, categoria),
    CONSTRAINT fk_soporte_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT chk_soporte_categoria CHECK (categoria IN ('BUG', 'RECLAMO', 'CONSULTA')),
    CONSTRAINT chk_soporte_estado CHECK (estado IN ('NUEVO', 'EN_ATENCION', 'ESPERANDO_RESPUESTA', 'RESUELTO'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE mensaje_soporte (
    id_mensaje INT NOT NULL AUTO_INCREMENT,
    id_conversacion INT NOT NULL,
    id_usuario_autor INT NOT NULL,
    mensaje TEXT NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_mensaje),
    KEY idx_mensaje_conversacion_fecha (id_conversacion, fecha_creacion),
    CONSTRAINT fk_mensaje_conversacion FOREIGN KEY (id_conversacion)
        REFERENCES conversacion_soporte (id_conversacion),
    CONSTRAINT fk_mensaje_autor FOREIGN KEY (id_usuario_autor) REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
