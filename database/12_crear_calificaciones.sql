USE ric_db;

CREATE TABLE calificaciones (
                                id_calificacion INT NOT NULL AUTO_INCREMENT,

                                id_actividad INT NOT NULL,
                                id_alumno_grupo INT NOT NULL,

                                puntaje DECIMAL(6,2) DEFAULT NULL,

                                fecha_registro DATETIME NOT NULL
                                                     DEFAULT CURRENT_TIMESTAMP,

                                fecha_modificacion DATETIME DEFAULT NULL,

                                id_usuario_responsable INT NOT NULL,

                                PRIMARY KEY (id_calificacion),

                                UNIQUE KEY uq_calificacion_actividad_alumno (
                                    id_actividad,
                                    id_alumno_grupo
                                    ),

                                INDEX idx_calificacion_alumno (id_alumno_grupo),
                                INDEX idx_calificacion_usuario (id_usuario_responsable),

                                CONSTRAINT fk_calificacion_actividad
                                    FOREIGN KEY (id_actividad)
                                        REFERENCES actividades(id_actividad)
                                        ON DELETE RESTRICT
                                        ON UPDATE CASCADE,

                                CONSTRAINT fk_calificacion_alumno_grupo
                                    FOREIGN KEY (id_alumno_grupo)
                                        REFERENCES alumnos_grupos(id_alumno_grupo)
                                        ON DELETE RESTRICT
                                        ON UPDATE CASCADE,

                                CONSTRAINT fk_calificacion_usuario
                                    FOREIGN KEY (id_usuario_responsable)
                                        REFERENCES usuarios(id_usuario)
                                        ON DELETE RESTRICT
                                        ON UPDATE CASCADE,

                                CONSTRAINT chk_calificacion_puntaje
                                    CHECK (puntaje IS NULL OR puntaje >= 0)

) ENGINE=InnoDB
DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_unicode_ci;