USE ric_db;

CREATE TABLE actividades (
                             id_actividad INT NOT NULL AUTO_INCREMENT,
                             id_criterio INT NOT NULL,

                             nombre VARCHAR(100) NOT NULL,
                             descripcion VARCHAR(255) DEFAULT NULL,

                             puntaje_maximo DECIMAL(6,2) NOT NULL,

                             fecha_registro DATETIME NOT NULL
                                                      DEFAULT CURRENT_TIMESTAMP,

                             estado TINYINT NOT NULL DEFAULT 1,

                             PRIMARY KEY (id_actividad),

                             INDEX idx_actividad_criterio (id_criterio),

                             CONSTRAINT fk_actividad_criterio
                                 FOREIGN KEY (id_criterio)
                                     REFERENCES criterios_evaluacion(id_criterio)
                                     ON DELETE RESTRICT
                                     ON UPDATE CASCADE,

                             CONSTRAINT chk_actividad_puntaje
                                 CHECK (puntaje_maximo > 0),

                             CONSTRAINT chk_actividad_estado
                                 CHECK (estado IN (0, 1))

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;